package ru.pushelectrotrans.pushkinskoemetro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ru.pushelectrotrans.pushkinskoemetro.ui.MetroApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MetroApp()
        }
    }
}
