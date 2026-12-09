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
import com.example.ternakku.ui.theme.TernakkuTheme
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.ViewModelFactory
import com.example.ternakku.viewmodel.HewanViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        setContent {
            TernakkuTheme {
                val authViewModel: AuthViewModel = viewModel(
                    factory = ViewModelFactory()
                )

                val hewanViewModel: HewanViewModel = viewModel(
                    factory = ViewModelFactory()
                )

                val navController = rememberNavController()
                var token by remember { mutableStateOf("") }

                var hewanDipilih by remember {
                    mutableStateOf<com.example.ternakku.model.Hewan?>(null)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        composable("login") {
                            HalamanLogin(
                                authViewModel = authViewModel,
                                onDaftar = {
                                    navController.navigate("register")
                                },
                                onLoginBerhasil = { jwt ->
                                    token = jwt

                                    getSharedPreferences("TernakKU", MODE_PRIVATE)
                                        .edit()
                                        .putString("token", jwt)
                                        .apply()

                                    navController.navigate("home") {
                                        popUpTo("login") {
                                            inclusive = true
                                        }
                                    }
                                }
                            )
                        }

                        composable("register") {
                            HalamanRegister(
                                authViewModel = authViewModel,
                                onLogin = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("home") {
                            HalamanHome(
                                token = token,
                                hewanViewModel = hewanViewModel,
                                onTambah = {
                                    navController.navigate("tambah")
                                },
                                onLogout = {
                                    getSharedPreferences("TernakKU", MODE_PRIVATE)
                                        .edit()
                                        .remove("token")
                                        .apply()

                                    token = ""

                                    navController.navigate("login") {
                                        popUpTo("home") {
                                            inclusive = true
                                        }
                                    }
                                },
                                onEdit = { hewan ->
                                    hewanDipilih = hewan
                                    navController.navigate("edit")
                                }
                            )
                        }

                        composable("tambah") {
                            HalamanTambahHewan(
                                token = token,
                                hewanViewModel = hewanViewModel,
                                onKembali = {
                                    navController.popBackStack()
                                },
                                onBerhasil = {
                                    hewanViewModel.muatHewan(token)
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("edit") {
                            HalamanTambahHewan(
                                token = token,
                                hewanViewModel = hewanViewModel,
                                hewanAwal = hewanDipilih,
                                onKembali = {
                                    hewanDipilih = null
                                    navController.popBackStack()
                                },
                                onBerhasil = {
                                    hewanDipilih = null
                                    hewanViewModel.muatHewan(token)
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }

    }
}

@Composable
fun HalamanLogin(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel,
    onDaftar: () -> Unit,
    onLoginBerhasil: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var pesan by remember { mutableStateOf("") }
    val loading = authViewModel.loading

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
            visualTransformation = if (passwordVisible)
                VisualTransformation.None
            else
                PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = {
                    passwordVisible = !passwordVisible
                }) {
                    Icon(
                        imageVector = if (passwordVisible)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff,
                        contentDescription = "Tampilkan password"
                    )
                }
            },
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

                authViewModel.login(email, password) { sukses, message, jwt ->
                    if (sukses && jwt != null) {
                        onLoginBerhasil(jwt)
                    } else {
                        pesan = message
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
    authViewModel: AuthViewModel,
    onLogin: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var pesan by remember { mutableStateOf("") }
    val loading = authViewModel.loading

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

                authViewModel.register(username, email, password) { sukses, message ->
                    if (sukses) {
                        onLogin()
                    } else {
                        pesan = message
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
    hewanViewModel: HewanViewModel,
    onLogout: () -> Unit,
    onTambah: () -> Unit,
    onEdit: (com.example.ternakku.model.Hewan) -> Unit
) {

    val daftarHewan = hewanViewModel.daftarHewan
    val pesan = hewanViewModel.pesan
    val loading = hewanViewModel.loading

    var pencarian by remember { mutableStateOf("") }

    val hewanTampil = daftarHewan.filter { hewan ->
        hewan.nama.contains(pencarian, ignoreCase = true) ||
                hewan.jenis.contains(pencarian, ignoreCase = true)
    }

    var pesanHapus by remember { mutableStateOf("") }

    var hewanDipilihHapus by remember {
        mutableStateOf<com.example.ternakku.model.Hewan?>(null)
    }

    var tampilkanDialogHapus by remember {
        mutableStateOf(false)
    }

    var menghapus by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(token) {
        hewanViewModel.muatHewan(token)
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .padding(bottom = 80.dp)
        ) {

            // Judul dan tombol refresh serta logout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "TernakKU",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )

                Row {

                    // Tombol Refresh
                    IconButton(
                        onClick = {
                            hewanViewModel.muatHewan(token)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh"
                        )
                    }

                    // Tombol Logout
                    IconButton(
                        onClick = onLogout
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Daftar Hewan Ternak")

            Spacer(modifier = Modifier.height(16.dp))

            // Kolom pencarian
            OutlinedTextField(
                value = pencarian,
                onValueChange = { pencarian = it },
                label = { Text("Cari nama atau jenis hewan") },
                placeholder = { Text("Contoh: Sapi atau Alex") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                trailingIcon = {
                    if (pencarian.isNotEmpty()) {
                        TextButton(
                            onClick = { pencarian = "" }
                        ) {
                            Text("Hapus")
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Menampilkan data hewan
            if (loading) {

                CircularProgressIndicator()

            } else if (pesan.isNotEmpty()) {

                Text(pesan)

            } else {

                if (hewanTampil.isEmpty()) {

                    Text(
                        if (pencarian.isNotEmpty()) {
                            "Hewan tidak ditemukan"
                        } else {
                            "Belum ada data hewan"
                        }
                    )

                } else {

                    hewanTampil.forEach { hewan ->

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

                                // Tombol Edit
                                OutlinedButton(
                                    onClick = {
                                        onEdit(hewan)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Edit Hewan")
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Tombol Hapus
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
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Tombol Tambah di pojok kanan bawah
        FloatingActionButton(
            onClick = onTambah,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Tambah Hewan"
            )
        }
    }

    // Dialog konfirmasi hapus
    if (tampilkanDialogHapus && hewanDipilihHapus != null) {

        AlertDialog(
            onDismissRequest = {
                if (!menghapus) {
                    tampilkanDialogHapus = false
                    hewanDipilihHapus = null
                    pesanHapus = ""
                }
            },

            title = {
                Text("Hapus Hewan?")
            },

            text = {
                Column {

                    Text(
                        "Apakah kamu yakin ingin menghapus " +
                                "${hewanDipilihHapus?.nama}? Data yang dihapus tidak dapat dikembalikan."
                    )

                    if (pesanHapus.isNotEmpty()) {
                        Text(
                            text = pesanHapus,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    enabled = !menghapus,
                    onClick = {

                        menghapus = true

                        hewanViewModel.hapusHewan(
                            token,
                            hewanDipilihHapus!!.id
                        ) { sukses, message ->

                            if (sukses) {
                                tampilkanDialogHapus = false
                                hewanDipilihHapus = null
                                pesanHapus = ""

                                hewanViewModel.muatHewan(token)

                            } else {
                                pesanHapus = message
                            }

                            menghapus = false
                        }
                    }
                ) {
                    Text(
                        if (menghapus) "Menghapus..." else "Ya, Hapus",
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
                        pesanHapus = ""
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
    hewanViewModel: HewanViewModel,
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

                loading = true
                pesan = ""

                val request = HewanRequest(
                    nama = namaBersih,
                    jenis = jenisBersih,
                    tanggal_lahir = tanggal.ifBlank { null },
                    harga = hargaAngka ?: 0,
                    status = status
                )

                if (hewanAwal == null) {
                    hewanViewModel.tambahHewan(token, request) { sukses, message ->
                        loading = false

                        if (sukses) {
                            onBerhasil()
                        } else {
                            pesan = message
                        }
                    }
                } else {
                    hewanViewModel.editHewan(
                        token,
                        hewanAwal.id,
                        request
                    ) { sukses, message ->
                        loading = false

                        if (sukses) {
                            onBerhasil()
                        } else {
                            pesan = message
                        }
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

