package com.attendcalc.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CalculatorInputFields(
    totalClasses: String,
    onTotalClassesChange: (String) -> Unit,
    attendedClasses: String,
    onAttendedClassesChange: (String) -> Unit,
    targetPercentage: String,
    onTargetPercentageChange: (String) -> Unit,
    error: String?,
    onDone: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Card(
        modifier = Modifier.fillMaxWidth().shadow(16.dp, RoundedCornerShape(24.dp), spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            val totalError = if (error?.contains("Total", ignoreCase = true) == true) error else null
            PremiumTextField(
                value = totalClasses,
                onValueChange = onTotalClassesChange,
                label = "Total Classes",
                placeholder = "Example: 120",
                icon = Icons.Outlined.DateRange,
                iconTint = MaterialTheme.colorScheme.primary,
                imeAction = ImeAction.Next,
                errorText = totalError ?: if (error == "Please fill all fields" && totalClasses.isEmpty()) error else null,
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
            )
            Spacer(modifier = Modifier.height(16.dp))
            val attendedError = if (error?.contains("Attended", ignoreCase = true) == true) error else null
            PremiumTextField(
                value = attendedClasses,
                onValueChange = onAttendedClassesChange,
                label = "Classes Attended",
                placeholder = "Example: 98",
                icon = Icons.Outlined.CheckCircle,
                iconTint = MaterialTheme.colorScheme.secondary,
                imeAction = ImeAction.Next,
                errorText = attendedError ?: if (error == "Please fill all fields" && attendedClasses.isEmpty()) error else null,
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
            )
            Spacer(modifier = Modifier.height(16.dp))
            val targetError = if (error?.contains("Target", ignoreCase = true) == true) error else null
            PremiumTextField(
                value = targetPercentage,
                onValueChange = onTargetPercentageChange,
                label = "Required Attendance %",
                placeholder = "Example: 75",
                icon = Icons.Outlined.Place,
                iconTint = MaterialTheme.colorScheme.tertiary,
                imeAction = ImeAction.Done,
                errorText = targetError ?: if (error == "Please fill all fields" && targetPercentage.isEmpty()) error else null,
                keyboardActions = KeyboardActions(onDone = { onDone() })
            )
        }
    }
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    imeAction: ImeAction,
    errorText: String?,
    keyboardActions: KeyboardActions
) {
    val bringIntoViewRequester = androidx.compose.runtime.remember { BringIntoViewRequester() }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    Column(
        modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = { Text(placeholder) },
            leadingIcon = { Icon(icon, contentDescription = null, tint = iconTint) },
            isError = errorText != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
            keyboardActions = keyboardActions,
            modifier = Modifier.fillMaxWidth().onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    coroutineScope.launch {
                        delay(200)
                        bringIntoViewRequester.bringIntoView()
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
