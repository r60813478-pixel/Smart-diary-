package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.DiaryAppRoot
import com.example.ui.DiaryViewModel
import com.example.ui.theme.DiaryLockTheme

class MainActivity : ComponentActivity() {
    private val diaryViewModel: DiaryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiaryLockTheme {
                DiaryAppRoot(viewModel = diaryViewModel)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        diaryViewModel.onAppBackgrounded()
    }
}
