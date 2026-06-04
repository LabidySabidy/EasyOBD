package com.easyobd.feature.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.easyobd.core.designsystem.component.*
import com.easyobd.core.designsystem.theme.*
import com.easyobd.core.database.entity.VehicleEntity

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onComplete: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var page by remember { mutableIntStateOf(0) }
    val totalPages = 3

    Column(modifier = Modifier.fillMaxSize()) {
        // Status bar spacer
        Spacer(Modifier.height(50.dp))

        // Page indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(totalPages) { i ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(if (i == page) 24.dp else 8.dp, 8.dp)
                        .background(
                            if (i == page) Amber else Surface4,
                            RoundedCornerShape(4.dp)
                        )
                )
            }
        }

        Spacer(Modifier.height(40.dp))

        // Page content
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (page) {
                0 -> WelcomePage(onNext = { page = 1 })
                1 -> AddVehiclePage(
                    name = uiState.vehicleName,
                    make = uiState.vehicleMake,
                    model = uiState.vehicleModel,
                    year = uiState.vehicleYear,
                    engine = uiState.vehicleEngine,
                    onNameChange = viewModel::setName,
                    onMakeChange = viewModel::setMake,
                    onModelChange = viewModel::setModel,
                    onYearChange = viewModel::setYear,
                    onEngineChange = viewModel::setEngine,
                    onNext = { page = 2 }
                )
                2 -> PairAdapterPage(
                    onComplete = {
                        viewModel.completeOnboarding {
                            onComplete()
                        }
                    }
                )
            }
        }

        // Bottom nav
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (page > 0) {
                TextButton(onClick = { page -= 1 }) {
                    Text("Back", color = Text2)
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }
            Text(
                "${page + 1} of $totalPages",
                fontFamily = DataFontFamily,
                fontSize = 12.sp,
                color = Text3,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
            Spacer(Modifier.width(1.dp))
        }
    }
}

@Composable
private fun WelcomePage(onNext: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App icon placeholder
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(AmberDim, RoundedCornerShape(22.dp))
                .border(1.dp, AmberLine, RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("⚡", fontSize = 40.sp)
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "EasyOBD",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 40.sp,
            letterSpacing = (-0.8).sp,
            color = Text1
        )

        Spacer(Modifier.height(8.dp))

        Text(
            "Record. Review. Diagnose.",
            fontFamily = DataFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            letterSpacing = 0.6.sp,
            color = Amber2
        )

        Spacer(Modifier.height(24.dp))

        Text(
            "Connect an OBD-II adapter, record diagnostic sessions from your cars, and get pro-grade interactive charts with rule-based health insight — all on your phone, all offline.",
            fontFamily = DataFontFamily,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = Text2,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(48.dp))

        PrimaryButton(
            text = "Get Started",
            onClick = onNext,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AddVehiclePage(
    name: String,
    make: String,
    model: String,
    year: String,
    engine: String,
    onNameChange: (String) -> Unit,
    onMakeChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onEngineChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Your first vehicle",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            letterSpacing = (-0.64).sp,
            color = Text1,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(6.dp))

        Text(
            "Add the car you'll be diagnosing. You can add more later.",
            fontFamily = DataFontFamily,
            fontSize = 13.sp,
            color = Text2,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(28.dp))

        // Name
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Vehicle name", fontFamily = DataFontFamily, fontSize = 12.sp) },
            placeholder = { Text("E46 330i", fontFamily = DataFontFamily, color = Text3) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = obdFieldColors()
        )

        Spacer(Modifier.height(12.dp))

        // Make
        OutlinedTextField(
            value = make,
            onValueChange = onMakeChange,
            label = { Text("Make", fontFamily = DataFontFamily, fontSize = 12.sp) },
            placeholder = { Text("BMW", fontFamily = DataFontFamily, color = Text3) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = obdFieldColors()
        )

        Spacer(Modifier.height(12.dp))

        // Model
        OutlinedTextField(
            value = model,
            onValueChange = onModelChange,
            label = { Text("Model", fontFamily = DataFontFamily, fontSize = 12.sp) },
            placeholder = { Text("330ci", fontFamily = DataFontFamily, color = Text3) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = obdFieldColors()
        )

        Spacer(Modifier.height(12.dp))

        // Year + Engine row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = year,
                onValueChange = onYearChange,
                label = { Text("Year", fontFamily = DataFontFamily, fontSize = 12.sp) },
                placeholder = { Text("2001", fontFamily = DataFontFamily, color = Text3) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                colors = obdFieldColors()
            )
            OutlinedTextField(
                value = engine,
                onValueChange = onEngineChange,
                label = { Text("Engine code", fontFamily = DataFontFamily, fontSize = 12.sp) },
                placeholder = { Text("M54B30", fontFamily = DataFontFamily, color = Text3) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = obdFieldColors()
            )
        }

        Spacer(Modifier.height(32.dp))

        val canProceed = name.isNotBlank() && make.isNotBlank() && year.toIntOrNull() != null

        PrimaryButton(
            text = "Continue",
            onClick = onNext,
            enabled = canProceed,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PairAdapterPage(onComplete: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .background(StatusOkDim, RoundedCornerShape(22.dp))
                .border(1.dp, StatusOk.copy(alpha = 0.3f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("🔌", fontSize = 40.sp)
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "Connect your adapter",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            letterSpacing = (-0.56).sp,
            color = Text1,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))

        // Instructions list
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PairStep("1", "Plug the OBD-II adapter into your car's diagnostic port (usually under the dash).")
            PairStep("2", "Turn the ignition to position II (engine off). The adapter LED should light up.")
            PairStep("3", "Pair via Bluetooth in your phone's Settings app. The adapter name is usually \"OBDII\" or \"VEI-327\".")
            PairStep("4", "Come back here and tap \"Connect & Record\" on the Garage screen to start your first session.")
        }

        Spacer(Modifier.height(40.dp))

        Text(
            "You can always pair a different adapter later from Settings → Connection.",
            fontFamily = DataFontFamily,
            fontSize = 12.sp,
            color = Text3,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        PrimaryButton(
            text = "Go to Garage",
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PairStep(number: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(AmberDim, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number,
                fontFamily = DataFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Amber2
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            fontFamily = DataFontFamily,
            fontSize = 13.sp,
            lineHeight = 20.sp,
            color = Text2,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun obdFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Text1,
    unfocusedTextColor = Text1,
    focusedContainerColor = Surface1,
    unfocusedContainerColor = Surface1,
    focusedBorderColor = AmberDim,
    unfocusedBorderColor = LineColor,
    focusedLabelColor = Text3,
    unfocusedLabelColor = Text3,
    cursorColor = Amber
)
