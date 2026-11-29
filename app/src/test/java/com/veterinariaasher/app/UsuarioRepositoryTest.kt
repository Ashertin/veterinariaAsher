package com.veterinariaasher.app

import com.veterinariaasher.app.data.local.UsuarioDao
import com.veterinariaasher.app.data.local.UsuarioEntity
import com.veterinariaasher.app.data.remote.RetrofitClient
import com.veterinariaasher.app.data.remote.UsuarioApi
import com.veterinariaasher.app.data.repository.UsuarioRepository
import com.veterinariaasher.app.data.session.Claves
import com.veterinariaasher.app.data.session.Sesion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Cuentas compartidas entre teléfonos con contraseñas cifradas. */
class UsuarioRepositoryTest {

    /** Room simulado en memoria (un "teléfono"). */
    private class DaoFalso : UsuarioDao {
        val filas = MutableStateFlow<List<UsuarioEntity>>(emptyList())
        override suspend fun buscarPorUsuario(usuario: String) = filas.value.firstOrNull { it.usuario == usuario }
        override fun observarTodos(): Flow<List<UsuarioEntity>> = filas
        override fun observarPorId(id: Int): Flow<UsuarioEntity?> = filas.map { l -> l.firstOrNull { it.id == id } }
        override suspend fun insertarTodos(usuarios: List<UsuarioEntity>) { usuarios.forEach { insertar(it) } }
        override suspend fun actualizar(usuario: UsuarioEntity) {
            filas.value = filas.value.map { if (it.id == usuario.id) usuario else it }
        }
        override suspend fun insertar(usuario: UsuarioEntity): Long {
            if (buscarPorUsuario(usuario.usuario) != null) return -1
            val id = (filas.value.maxOfOrNull { it.id } ?: 0) + 1
            filas.value = filas.value + usuario.copy(id = id)
            return id.toLong()
        }
    }

    private class SesionFalsa : Sesion {
        override val usuarioId: StateFlow<Int?> = MutableStateFlow(null)
        override fun iniciar(id: Int) { (usuarioId as MutableStateFlow).value = id }
        override fun cerrar() { (usuarioId as MutableStateFlow).value = null }
    }

    private lateinit var servidor: MockWebServer
    private lateinit var api: UsuarioApi

    @Before
    fun preparar() {
        servidor = MockWebServer().apply { start() }
        api = RetrofitClient.crear(servidor.url("/api/v1/").toString()).create(UsuarioApi::class.java)
    }

    @After
    fun cerrar() = servidor.shutdown()

    private fun json(code: Int, body: String) =
        MockResponse().setResponseCode(code).setHeader("Content-Type", "application/json").setBody(body)

    private fun telefono(dao: DaoFalso = DaoFalso()) = Triple(UsuarioRepository(dao, SesionFalsa(), api), dao, dao)

    @Test
    fun cifrado_noGuardaLaClaveYVerificaBien() {
        val h = Claves.hash("1234")
        assertTrue(h.startsWith("pbkdf2$"))
        assertTrue(Claves.verificar("1234", h))
        assertFalse(Claves.verificar("12345", h))
        assertNotEquals(h, Claves.hash("1234")) // sal distinta cada vez
        assertTrue(Claves.verificar("vieja", "vieja")) // cuentas antiguas en texto plano
    }

    @Test
    fun entrarDesdeOtroTelefono_conLaCuentaDelServidor() = runTest {
        val hash = Claves.hash("secreta")
        servidor.enqueue(json(200, """[{"id":"7","registro":"cuenta","usuario":"luna","nombre":"Luisa","clave":"$hash"}]"""))
        val (repo, dao) = telefono()

        val u = repo.iniciarSesion("Luna ", "secreta").getOrThrow()

        assertEquals("Luisa", u.nombre)
        assertEquals("/api/v1/prestadores?usuario=luna&registro=cuenta", servidor.takeRequest().path)
        assertNotNull(dao.buscarPorUsuario("luna")) // queda guardada en este teléfono
    }

    @Test
    fun claveIncorrecta_noEntra() = runTest {
        servidor.enqueue(json(200, """[{"id":"7","registro":"cuenta","usuario":"luna","nombre":"Luisa","clave":"${Claves.hash("secreta")}"}]"""))
        val (repo, _) = telefono()
        assertEquals("Usuario o contraseña incorrectos", repo.iniciarSesion("luna", "otra").exceptionOrNull()?.message)
    }

    @Test
    fun cuentaAntiguaDelTelefono_seSubeCifradaAlServidor() = runTest {
        val dao = DaoFalso()
        dao.insertar(UsuarioEntity(usuario = "luna", clave = "1234", nombre = "Luisa")) // creada antes, en texto plano
        servidor.enqueue(json(404, "\"Not found\""))      // no existe en el servidor
        servidor.enqueue(json(201, """{"id":"9"}"""))     // se crea
        val (repo, _) = telefono(dao)

        repo.iniciarSesion("luna", "1234").getOrThrow()

        servidor.takeRequest()
        val subida = servidor.takeRequest()
        assertEquals("POST", subida.method)
        val cuerpo = subida.body.readUtf8()
        assertTrue(cuerpo.contains("pbkdf2$"))
        assertFalse(cuerpo.contains("\"clave\":\"1234\""))
        assertTrue(Claves.esHash(dao.buscarPorUsuario("luna")!!.clave)) // también se cifra en el teléfono
    }

    @Test
    fun registrar_usuarioQueExisteEnOtroTelefono_seRechaza() = runTest {
        servidor.enqueue(json(200, """[{"id":"1","registro":"cuenta","usuario":"pepe","clave":"x"}]"""))
        val (repo, _) = telefono()
        assertEquals("El usuario \"pepe\" ya existe, elige otro", repo.registrar("Otro", "pepe", "1234").exceptionOrNull()?.message)
        assertEquals(1, servidor.requestCount) // no se creó nada
    }

    @Test
    fun registrar_creaLaCuentaEnElServidorConClaveCifrada() = runTest {
        servidor.enqueue(json(404, "\"Not found\""))
        servidor.enqueue(json(201, """{"id":"3"}"""))
        val (repo, dao) = telefono()

        repo.registrar("Camila", "cami", "mi-clave").getOrThrow()

        servidor.takeRequest()
        val cuerpo = servidor.takeRequest().body.readUtf8()
        assertTrue(cuerpo.contains("\"usuario\":\"cami\""))
        assertFalse(cuerpo.contains("mi-clave"))
        assertNotNull(dao.buscarPorUsuario("cami"))
    }

    @Test
    fun sinInternet_entraConLaCopiaDelTelefonoPeroNoRegistra() = runTest {
        val dao = DaoFalso()
        dao.insertar(UsuarioEntity(usuario = "luna", clave = Claves.hash("1234"), nombre = "Luisa"))
        servidor.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        val (repo, _) = telefono(dao)
        assertTrue(repo.iniciarSesion("luna", "1234").isSuccess)

        servidor.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))
        assertTrue(repo.registrar("Nuevo", "nuevo", "1234").isFailure)
    }

    @Test
    fun cambiarClave_actualizaElServidorYLaClaveViejaDejaDeServir() = runTest {
        val vieja = Claves.hash("1234")
        servidor.enqueue(json(200, """[{"id":"1","registro":"cuenta","usuario":"asher","nombre":"Asher","clave":"$vieja"}]""")) // login
        val (repo, dao) = telefono()
        repo.iniciarSesion("asher", "1234").getOrThrow()
        servidor.takeRequest()

        servidor.enqueue(json(200, """[{"id":"1","registro":"cuenta","usuario":"asher","nombre":"Asher","clave":"$vieja"}]""")) // buscar
        servidor.enqueue(json(200, """{"id":"1"}"""))                                                       // PUT
        repo.cambiarClave("1234", "Privada9").getOrThrow()

        servidor.takeRequest()
        val put = servidor.takeRequest()
        assertEquals("PUT", put.method)
        assertEquals("/api/v1/prestadores/1", put.path)
        val nuevaLocal = dao.buscarPorUsuario("asher")!!.clave
        assertTrue(Claves.verificar("Privada9", nuevaLocal))
        assertFalse(Claves.verificar("1234", nuevaLocal))
    }

    @Test
    fun cambiarClave_conLaActualIncorrecta_falla() = runTest {
        val vieja = Claves.hash("1234")
        servidor.enqueue(json(200, """[{"id":"1","registro":"cuenta","usuario":"asher","nombre":"Asher","clave":"$vieja"}]"""))
        val (repo, _) = telefono()
        repo.iniciarSesion("asher", "1234").getOrThrow()
        servidor.enqueue(json(200, """[{"id":"1","registro":"cuenta","usuario":"asher","nombre":"Asher","clave":"$vieja"}]"""))
        assertEquals("La contraseña actual no es correcta", repo.cambiarClave("9999", "Nueva1").exceptionOrNull()?.message)
    }
}
