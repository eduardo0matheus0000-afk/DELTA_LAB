package com.deltalab.app.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deltalab.core.designsystem.DeltaLime
import com.deltalab.core.designsystem.MutedText
import com.deltalab.core.designsystem.PrimaryText

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Bolt,
            contentDescription = "DELTA LAB",
            tint = DeltaLime,
            modifier = Modifier.height(72.dp),
        )
        Spacer(Modifier.height(20.dp))
        Text(
            text = "DELTA LAB",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Black,
            color = PrimaryText,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "LABORATÓRIO DE ENGENHARIA",
            style = MaterialTheme.typography.labelLarge,
            color = MutedText,
        )
        Spacer(Modifier.height(36.dp))
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(
                containerColor = DeltaLime,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text("INICIAR MISSÃO")
        }
    }
}
