package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.ternakku.api.RetrofitClient
import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.ui.theme.TernakkuTheme
import kotlinx.coroutines.launch
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TernakkuTheme {
                var halaman by remember { mutableStateOf("login") }
                var token by remember { mutableStateOf("") }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    when (halaman) {
                        "login" -> HalamanLogin(
                            modifier = Modifier.padding(innerPadding),
                            onDaftar = { halaman = "register" },
                            onLoginBerhasil = { jwt ->
                                token = jwt

                                getSharedPreferences("TernakKU", MODE_PRIVATE)
                                    .edit()
                                    .putString("token", jwt)
                                    .apply()

                                halaman = "home"
                            }
                        )

                        "register" -> HalamanRegister(
                            modifier = Modifier.padding(innerPadding),
                            onLogin = { halaman = "login" }
                        )

                        "home" -> HalamanHome(
                            modifier = Modifier.padding(innerPadding),
                            token = token,
                            onLogout = {
                                getSharedPreferences("TernakKU", MODE_PRIVATE)
                                    .edit()
                                    .remove("token")
                                    .apply()

                                token = ""
                                halaman = "login"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HalamanLogin(
    modifier: Modifier = Modifier,
    onDaftar: () -> Unit,
    onLoginBerhasil: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var pesan by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "TernakKU",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Login ke akun Anda")

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (pesan.isNotEmpty()) {
            Text(
                text = pesan,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    pesan = "Email dan password wajib diisi"
                    return@Button
                }

                scope.launch {
                    loading = true
                    pesan = ""

                    try {
                        val response = RetrofitClient.instance.login(
                            LoginRequest(email, password)
                        )

                        if (response.isSuccessful) {
                            val hasil = response.body()

                            if (!hasil?.token.isNullOrBlank()) {
                                onLoginBerhasil(hasil!!.token!!)
                            } else {
                                pesan = "Token tidak ditemukan"
                            }
                        } else {
                            val error = response.errorBody()?.string()
                            pesan = try {
                                JSONObject(error ?: "{}")
                                    .optString("message", "Login gagal")
                            } catch (e: Exception) {
                                "Login gagal: ${response.code()}"
                            }
                        }

                    } catch (e: Exception) {
                        pesan = "Gagal terhubung ke server: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Text(if (loading) "Memproses..." else "Masuk")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onDaftar) {
            Text("Belum punya akun? Daftar")
        }
    }
}

@Composable
fun HalamanRegister(
    modifier: Modifier = Modifier,
    onLogin: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var pesan by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Daftar TernakKU",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Buat akun baru Anda")

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (pesan.isNotEmpty()) {
            Text(
                text = pesan,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = {
                if (username.isBlank() || email.isBlank() || password.isBlank()) {
                    pesan = "Semua data wajib diisi"
                    return@Button
                }

                if (username.length < 3 || username.any { it.isWhitespace() }) {
                    pesan = "Username minimal 3 karakter dan tanpa spasi"
                    return@Button
                }

                if (password.length < 8) {
                    pesan = "Password minimal 8 karakter"
                    return@Button
                }

                scope.launch {
                    loading = true
                    pesan = ""

                    try {
                        val response = RetrofitClient.instance.register(
                            RegisterRequest(username, email, password)
                        )

                        if (response.isSuccessful) {
                            pesan = "Registrasi berhasil! Silakan login."
                            onLogin()
                        } else {
                            val error = response.errorBody()?.string()
                            pesan = try {
                                JSONObject(error ?: "{}")
                                    .optString("message", "Registrasi gagal")
                            } catch (e: Exception) {
                                "Registrasi gagal: ${response.code()}"
                            }
                        }

                    } catch (e: Exception) {
                        pesan = "Gagal terhubung ke server: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        ) {
            Text(if (loading) "Memproses..." else "Daftar")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onLogin) {
            Text("Sudah punya akun? Login")
        }
    }
}


@Composable
fun HalamanHome(
    modifier: Modifier = Modifier,
    token: String,
    onLogout: () -> Unit
) {
    var daftarHewan by remember {
        mutableStateOf<List<com.example.ternakku.model.Hewan>>(emptyList())
    }
    var pesan by remember { mutableStateOf("Memuat data...") }
    var loading by remember { mutableStateOf(true) }

    val scope = rememberCoroutineScope()

    fun muatHewan() {
        scope.launch {
            loading = true
            pesan = ""

            try {
                val response = RetrofitClient.instance.getHewan("Bearer $token")

                if (response.isSuccessful) {
                    daftarHewan = response.body()?.data ?: emptyList()
                    pesan = if (daftarHewan.isEmpty()) {
                        "Belum ada data hewan."
                    } else {
                        ""
                    }
                } else {
                    pesan = "Gagal mengambil data: ${response.code()}"
                }
            } catch (e: Exception) {
                pesan = "Koneksi gagal: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(token) {
        muatHewan()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            "TernakKU",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Daftar Hewan Ternak")

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = { muatHewan() }) {
            Text("Muat Ulang")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (loading) {
            CircularProgressIndicator()
        } else if (pesan.isNotEmpty()) {
            Text(pesan)
        } else {
            daftarHewan.forEach { hewan ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            hewan.nama,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Jenis: ${hewan.jenis}")
                        Text("Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}")
                        Text("Harga: Rp${hewan.harga}")
                        Text("Status: ${hewan.status}")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }
    }
}

