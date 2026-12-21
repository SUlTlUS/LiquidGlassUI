package dev.liquidglass.coui.sample

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.runtime.LaunchedEffect

/**
 * Secondary host Activity for sub-routes (`Category`, `Demo`, `Gallery`, `SingleItemCatalog`,
 * `SingleItemDetail`, `MappingSubPage`, `About`) so ColorOS 17 WMShell provides native Activity
 * enter/exit transitions and native Predictive Back follow-hand gestures.
 */
class CouiSampleSubActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rawRoute = intent?.getStringExtra(EXTRA_ROUTE)
        if (rawRoute.isNullOrBlank()) {
            finish()
            return
        }
        val route = SampleRoute.decode(rawRoute)
        if (route == SampleRoute.Main) {
            finish()
            return
        }

        setCouiSampleContent(
            navigator = {
                rememberActivitySampleNavigator(
                    onPush = { next -> startActivity(createIntent(this, next)) },
                    onPop = {
                        finish()
                        true
                    },
                )
            },
        ) {
            val navigator = LocalSampleNavigator.current
            SampleRouteContent(
                route = route,
                onInvalidRoute = {
                    LaunchedEffect(route) {
                        navigator.pop()
                    }
                },
            )
        }
    }

    companion object {
        const val EXTRA_ROUTE = "coui_sample_route"

        fun createIntent(context: Context, route: SampleRoute): Intent =
            Intent(context, CouiSampleSubActivity::class.java).putExtra(EXTRA_ROUTE, route.encode())
    }
}
