package com.example.feature_auth.ui.screen

import android.net.Uri
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.domain.model.Bage
import com.example.domain.model.UserModel
import com.example.domain.model.donation.DonationModel
import com.example.domain.model.donation.DonationStatus
import com.example.domain.model.donation.DonationType
import com.example.feature_auth.R
import com.example.feature_auth.utils.toTitleRes
import com.example.feature_auth.viewmodel.ProfileViewModel
import com.example.feature_common.ui.theme.BlackHanSans
import com.example.feature_common.util.navigation.Routes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProfileApp(
    navController: NavController = rememberNavController(),
    viewModel: ProfileViewModel = viewModel(),
    modifier: Modifier = Modifier,
    onLogoutClick: () -> Unit
) {
    val uiState by viewModel.profileUiState.collectAsStateWithLifecycle()
    var certificateToView by remember { mutableStateOf<Uri?>(null) }
    var donationToEdit by remember { mutableStateOf<DonationModel?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (uiState.isLoading && !uiState.isInitialized) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (uiState.error != null && !uiState.isInitialized) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "Ошибка: ${uiState.error}", color = MaterialTheme.colorScheme.error)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 8.dp, top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Профиль",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = onLogoutClick) {
                            Text(stringResource(R.string.logout))
                        }
                    }
                }
                item { UserInfo(navController = navController, userModel = uiState.userModel) }
                item { CountOfDonation(uiState.donations) }
                item { UserBages(uiState.userModel.bages ?: emptyList()) }

                items(uiState.donations, key = { it.id ?: "${it.date}-${it.donationType}" }) { donation ->
                    DonationInfoCard(
                        donation = donation,
                        onViewCertificate = {
                            donation.certificateUri?.let { certificateToView = it }
                        },
                        onEdit = {
                            donationToEdit = donation
                        }
                    )
                }

                item { Spacer(modifier = Modifier.size(24.dp)) }
            }
        }
    }

    certificateToView?.let { uri ->
        CertificateDialog(uri = uri, onDismiss = { certificateToView = null })
    }

    donationToEdit?.let { donation ->
        DonationEditDialog(
            donation = donation,
            onDismiss = { donationToEdit = null },
            onSave = { date, type ->
                donation.id?.let { id ->
                    viewModel.updateDonation(id, date, type)
                }
                donationToEdit = null
            },
            onDelete = {
                donation.id?.let { id ->
                    viewModel.deleteDonation(id)
                }
                donationToEdit = null
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DonationInfoCard(
    donation: DonationModel,
    onViewCertificate: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = donation.date.format(dateFormatter),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${donation.donationType.displayName} • ${donation.donationStatus.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (donation.certificateUri != null) {
                IconButton(onClick = onViewCertificate) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = "Открыть справку",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Редактировать донацию",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun CertificateDialog(uri: Uri, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Box(modifier = Modifier.padding(12.dp)) {
                AsyncImage(
                    model = uri,
                    contentDescription = "Справка о донации",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 560.dp),
                    contentScale = ContentScale.Fit
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DonationEditDialog(
    donation: DonationModel,
    onDismiss: () -> Unit,
    onSave: (LocalDate, DonationType) -> Unit,
    onDelete: () -> Unit
) {
    var date by remember(donation.id) { mutableStateOf(donation.date) }
    var type by remember(donation.id) { mutableStateOf(donation.donationType) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTypeMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Донация") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Дата: ${date.format(formatter)}")
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showTypeMenu = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Тип: ${type.displayName}")
                    }
                    DropdownMenu(
                        expanded = showTypeMenu,
                        onDismissRequest = { showTypeMenu = false }
                    ) {
                        DonationType.entries.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.displayName) },
                                onClick = {
                                    type = item
                                    showTypeMenu = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Дата не может быть позже сегодняшнего дня.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(date, type) }) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) {
                    Text("Отмена")
                }
            }
        }
    )

    if (showDatePicker) {
        DonationDatePicker(
            initialDate = date,
            onDateSelected = {
                date = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Удалить донацию?") },
            text = { Text("Запись будет удалена из истории без возможности восстановления.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }
                ) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonationDatePicker(
    initialDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val maxDateMillis = remember {
        LocalDate.now()
            .plusDays(1)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli() - 1
    }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= maxDateMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= LocalDate.now().year
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onDateSelected(
                            Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        )
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    ) {
        DatePicker(state = state)
    }
}

@Composable
fun UserBages(list: List<Bage>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        list.forEach { BageInfo(it) }
    }
}

@Composable
fun UserData(
    userModel: UserModel,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Text(
            text = userModel.name,
            fontSize = 25.sp,
            fontFamily = BlackHanSans,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(userModel.bloodType.toTitleRes()),
            fontSize = 25.sp,
            fontFamily = BlackHanSans,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = userModel.city ?: "Город не указан",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ProfileButtons(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = { navController.navigate(Routes.EditProfile.route) },
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.redactProfile),
                textAlign = TextAlign.Center
            )
        }
        Button(
            onClick = { navController.navigate(Routes.AddDonation.route) },
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(R.string.addDonation),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun UserInfo(navController: NavController, userModel: UserModel) {
    UserData(userModel)
    ProfileButtons(navController)
}

@Composable
fun BageInfo(
    bage: Bage,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Image(
            painter = painterResource(bage.bageIcon),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(48.dp)
        )
        Text(
            text = stringResource(bage.bageDescription),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun TypeOfDonation(
    @DrawableRes bloodType: Int,
    donationCount: Int,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            painter = painterResource(bloodType),
            contentDescription = null,
            modifier = modifier.size(32.dp),
            tint = Color.Unspecified
        )
        Text(
            text = donationCount.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
fun CountOfDonation(donations: List<DonationModel>) {
    val bloodCount = donations.count { it.donationType == DonationType.BLOOD }
    val plasmaCount = donations.count { it.donationType == DonationType.PLASMA }
    val thromboCount = donations.count { it.donationType == DonationType.THROMBOCYTE }
    val erythroCount = donations.count { it.donationType == DonationType.ERYTHROCYTE }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TypeOfDonation(R.drawable.blood, bloodCount)
            TypeOfDonation(R.drawable.plasma, plasmaCount)
            TypeOfDonation(R.drawable.thrombocyte, thromboCount)
            TypeOfDonation(R.drawable.erythrocyte, erythroCount)
        }
    }
}
