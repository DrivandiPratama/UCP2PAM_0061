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
import com.example.ternakku.model.HewanRequest
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.SelectableDates
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.ui.text.input.KeyboardType
import java.text.NumberFormat

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TernakkuTheme {
                var halaman by remember { mutableStateOf("login") }
                var token by remember { mutableStateOf("") }
                var hewanDipilih by remember {
                    mutableStateOf<com.example.ternakku.model.Hewan?>(null)
                }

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
                            onTambah = { halaman = "tambah" },
                            onLogout = {
                                getSharedPreferences("TernakKU", MODE_PRIVATE)
                                    .edit()
                                    .remove("token")
                                    .apply()

                                token = ""
                                halaman = "login"
                            },
                            onEdit = { hewan ->
                                hewanDipilih = hewan
                                halaman = "edit"
                            },
                        )
                        "tambah" -> HalamanTambahHewan(
                            modifier = Modifier.padding(innerPadding),
                            token = token,
                            onKembali = { halaman = "home" },
                            onBerhasil = { halaman = "home" }
                        )
                        "edit" -> HalamanTambahHewan(
                            modifier = Modifier.padding(innerPadding),
                            token = token,
                            hewanAwal = hewanDipilih,
                            onKembali = { halaman = "home" },
                            onBerhasil = {
                                hewanDipilih = null
                                halaman = "home"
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
    onLogout: () -> Unit,
    onTambah: () -> Unit,
    onEdit: (com.example.ternakku.model.Hewan) -> Unit
) {
    var daftarHewan by remember {
        mutableStateOf<List<com.example.ternakku.model.Hewan>>(emptyList())
    }
    var pesan by remember { mutableStateOf("Memuat data...") }
    var loading by remember { mutableStateOf(true) }

    // State untuk hapus hewan
    var hewanDipilihHapus by remember {
        mutableStateOf<com.example.ternakku.model.Hewan?>(null)
    }
    var tampilkanDialogHapus by remember { mutableStateOf(false) }
    var menghapus by remember { mutableStateOf(false) }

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

        Button(
            onClick = { muatHewan() }
        ) {
            Text("Muat Ulang")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onTambah,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Tambah Hewan")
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
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            hewan.nama,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Jenis: ${hewan.jenis}")
                        Text("Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}")
                        Text("Harga: Rp${hewan.harga}")
                        Text("Status: ${hewan.status}")

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = { onEdit(hewan) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Edit Hewan")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                hewanDipilihHapus = hewan
                                tampilkanDialogHapus = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !menghapus,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Hapus Hewan")
                        }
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

    // Dialog konfirmasi hapus
    if (tampilkanDialogHapus && hewanDipilihHapus != null) {
        AlertDialog(
            onDismissRequest = {
                if (!menghapus) {
                    tampilkanDialogHapus = false
                    hewanDipilihHapus = null
                }
            },
            title = {
                Text("Hapus Hewan?")
            },
            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus " +
                            "${hewanDipilihHapus?.nama}? Data yang dihapus tidak dapat dikembalikan."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !menghapus,
                    onClick = {
                        scope.launch {
                            menghapus = true

                            try {
                                val response = RetrofitClient.instance.hapusHewan(
                                    "Bearer $token",
                                    hewanDipilihHapus!!.id
                                )

                                if (response.isSuccessful) {
                                    tampilkanDialogHapus = false
                                    hewanDipilihHapus = null
                                    muatHewan()
                                } else {
                                    pesan = "Gagal menghapus hewan: ${response.code()}"
                                    tampilkanDialogHapus = false
                                    hewanDipilihHapus = null
                                }
                            } catch (e: Exception) {
                                pesan = "Koneksi gagal: ${e.message}"
                            } finally {
                                menghapus = false
                            }
                        }
                    }
                ) {
                    Text(
                        "Ya, Hapus",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !menghapus,
                    onClick = {
                        tampilkanDialogHapus = false
                        hewanDipilihHapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}



@Composable
fun HalamanTambahHewan(
    modifier: Modifier = Modifier,
    token: String,
    hewanAwal: com.example.ternakku.model.Hewan? = null,
    onKembali: () -> Unit,
    onBerhasil: () -> Unit
) {
    var nama by remember(hewanAwal?.id) {
        mutableStateOf(hewanAwal?.nama ?: "")
    }

    var jenis by remember(hewanAwal?.id) {
        mutableStateOf(hewanAwal?.jenis ?: "")
    }

    var tanggal by remember(hewanAwal?.id) {
        mutableStateOf(hewanAwal?.tanggal_lahir ?: "")
    }

    var harga by remember(hewanAwal?.id) {
        mutableStateOf(
            hewanAwal?.harga?.let {
                NumberFormat.getNumberInstance(Locale("id", "ID")).format(it)
            } ?: ""
        )
    }

    var status by remember(hewanAwal?.id) {
        mutableStateOf(hewanAwal?.status ?: "tersedia")
    }
    var pesan by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var tampilkanKalender by remember { mutableStateOf(false) }
    var namaError by remember { mutableStateOf("") }
    var jenisError by remember { mutableStateOf("") }
    var hargaError by remember { mutableStateOf("") }
    var tanggalError by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(
            if (hewanAwal == null) "Tambah Hewan" else "Edit Hewan",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = nama,
            onValueChange = {
                nama = it
                namaError = ""
            },
            label = { Text("Nama Hewan") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = namaError.isNotEmpty(),
            supportingText = {
                if (namaError.isNotEmpty()) {
                    Text(namaError)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = jenis,
            onValueChange = {
                jenis = it
                jenisError = ""
            },
            label = { Text("Jenis Hewan") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = jenisError.isNotEmpty(),
            supportingText = {
                if (jenisError.isNotEmpty()) {
                    Text(jenisError)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = tanggal,
            onValueChange = {},
            readOnly = true,
            label = { Text("Tanggal Lahir") },
            placeholder = { Text("Pilih tanggal lahir") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { tampilkanKalender = true },
            trailingIcon = {
                TextButton(onClick = { tampilkanKalender = true }) {
                    Text("Pilih")
                }
            },
            singleLine = true
        )

        if (tampilkanKalender) {
            val hariIni = Calendar.getInstance()

            val tanggalHariIniUtc = Calendar.getInstance(
                TimeZone.getTimeZone("UTC")
            ).apply {
                set(Calendar.YEAR, hariIni.get(Calendar.YEAR))
                set(Calendar.MONTH, hariIni.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, hariIni.get(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val datePickerState = rememberDatePickerState(
                selectableDates = object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        return utcTimeMillis <= tanggalHariIniUtc
                    }
                }
            )

            DatePickerDialog(
                onDismissRequest = {
                    tampilkanKalender = false
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                val formatter = SimpleDateFormat(
                                    "yyyy-MM-dd",
                                    Locale.US
                                ).apply {
                                    timeZone = TimeZone.getTimeZone("UTC")
                                }

                                tanggal = formatter.format(Date(it))
                            }

                            tampilkanKalender = false
                        }
                    ) {
                        Text("Pilih")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { tampilkanKalender = false }
                    ) {
                        Text("Batal")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = harga,
            onValueChange = { input ->
                hargaError = ""
                val angka = input.filter { it.isDigit() }

                harga = if (angka.isEmpty()) {
                    ""
                } else {
                    angka.toLongOrNull()?.let {
                        NumberFormat.getNumberInstance(Locale("id", "ID")).format(it)
                    } ?: harga
                }
            },
            label = { Text("Harga (Rp)") },
            placeholder = { Text("Contoh: 1.000.000") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = hargaError.isNotEmpty(),
            supportingText = {
                if (hargaError.isNotEmpty()) {
                    Text(hargaError)
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Status Hewan")

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = status == "tersedia",
                onClick = { status = "tersedia" }
            )
            Text("Tersedia")

            Spacer(modifier = Modifier.width(16.dp))

            RadioButton(
                selected = status == "terjual",
                onClick = { status = "terjual" }
            )
            Text("Terjual")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (pesan.isNotEmpty()) {
            Text(
                text = pesan,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val namaBersih = nama.trim()
                val jenisBersih = jenis.trim()
                val hargaAngka = harga.filter { it.isDigit() }.toIntOrNull()

                namaError = when {
                    namaBersih.isBlank() -> "Nama hewan wajib diisi"
                    namaBersih.length < 2 -> "Nama minimal 2 karakter"
                    namaBersih.all { it.isDigit() } -> "Nama tidak boleh hanya angka"
                    else -> ""
                }

                jenisError = when {
                    jenisBersih.isBlank() -> "Jenis hewan wajib diisi"
                    jenisBersih.length < 2 -> "Jenis minimal 2 karakter"
                    jenisBersih.all { it.isDigit() } -> "Jenis tidak boleh hanya angka"
                    else -> ""
                }

                hargaError = when {
                    harga.isBlank() -> "Harga wajib diisi"
                    hargaAngka == null -> "Harga harus berupa angka yang valid"
                    hargaAngka < 1000 -> "Harga minimal Rp1.000"
                    else -> ""
                }

                if (
                    namaError.isNotEmpty() ||
                    jenisError.isNotEmpty() ||
                    hargaError.isNotEmpty()
                ) {
                    return@Button
                }

                scope.launch {
                    loading = true
                    pesan = ""

                    try {
                        val request = HewanRequest(
                            nama = nama.trim(),
                            jenis = jenis.trim(),
                            tanggal_lahir = tanggal.ifBlank { null },
                            harga = hargaAngka ?: 0,
                            status = status
                        )

                        val response = if (hewanAwal == null) {
                            RetrofitClient.instance.tambahHewan(
                                "Bearer $token",
                                request
                            )
                        } else {
                            RetrofitClient.instance.editHewan(
                                "Bearer $token",
                                hewanAwal.id,
                                request
                            )
                        }
                        if (response.isSuccessful) {
                            onBerhasil()
                        } else {
                            val error = response.errorBody()?.string()
                            pesan = try {
                                JSONObject(error ?: "{}")
                                    .optString(
                                        "message",
                                        "Gagal menambahkan hewan"
                                    )
                            } catch (e: Exception) {
                                "Gagal menambahkan hewan: ${response.code()}"
                            }
                        }
                    } catch (e: Exception) {
                        pesan = "Koneksi gagal: ${e.message}"
                    } finally {
                        loading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading
        )
        {
            Text(
                if (loading) {
                    "Menyimpan..."
                } else if (hewanAwal == null) {
                    "Simpan Hewan"
                } else {
                    "Simpan Perubahan"
                }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onKembali,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }
    }
}


