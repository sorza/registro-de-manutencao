package br.com.registromanutencao

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import br.com.registromanutencao.ui.navigation.AppNavigation
import br.com.registromanutencao.ui.screens.ListaManutencaoScreen
import br.com.registromanutencao.ui.theme.RegistroDeManutençãoTheme
import br.com.registromanutencao.ui.viewmodel.ListaManutencaoViewModel
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import br.com.registromanutencao.data.sync.SyncScheduler

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            SyncScheduler.agendar(applicationContext)
        } catch (e: Exception) {
            android.util.Log.e("SYNC", "Não foi possível agendar a sincronização.", e)
        }
        enableEdgeToEdge()
        setContent {
            RegistroDeManutençãoTheme {
                permissaoApi()
                AppNavigation()
            }
        }

    }

    override fun onStart() {
        super.onStart()
        try {
            SyncScheduler.agendarExclusoesPendentesAoAbrir(applicationContext)
        } catch (e: Exception) {
                android.util.Log.e(
                    "SYNC",
                    "Não foi possível agendar a sincronização imediata das exclusões.",
                    e
                )
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    RegistroDeManutençãoTheme {
        Greeting("Android")
    }
}

@Composable
fun permissaoApi()
{
    val context = LocalContext.current

    val permissaoRedeLocal = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { concedida ->
            android.util.Log.d(
                "PERMISSAO_REDE",
                "Permissão concedida: $concedida"
            )
        }
    )

    LaunchedEffect(Unit) {

        if (Build.VERSION.SDK_INT >= 37) {

            val concedida = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_LOCAL_NETWORK
            ) == PackageManager.PERMISSION_GRANTED

            if (!concedida) {
                permissaoRedeLocal.launch(
                    Manifest.permission.ACCESS_LOCAL_NETWORK
                )
            }
        }
    }
}