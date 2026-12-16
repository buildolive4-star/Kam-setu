package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.JobSeedData
import com.example.model.JobFilters
import com.example.model.JobListing
import com.example.model.SortOption
import com.example.ui.components.CitySelectorBottomSheet
import com.example.ui.components.CompanyAvatarBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.KaamSetuJobCard
import com.example.ui.components.KaamSetuTopBar
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueContainer
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenContainer
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SurfaceMuted
import com.example.util.AppStrings
import com.example.viewmodel.KaamSetuUiState

// SCREEN 06 – HOME DASHBOARD
@Composable
fun HomeDashboardScreen(
    uiState: KaamSetuUiState,
    onSearchSubmit: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFilters: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectPreference: (String) -> Unit,
    onSelectCompany: (String) -> Unit,
    onOpenJobDetail: (String) -> Unit,
    onApplyJob: (String) -> Unit,
    onToggleSaveJob: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenResumeBuilder: () -> Unit,
    onOpenJobAlerts: () -> Unit,
    onChangeLocation: (String, String) -> Unit
) {
    val strings = AppStrings.forLanguage(uiState.settings.language)
    var localSearchText by remember(uiState.searchQuery) { mutableStateOf(uiState.searchQuery) }
    var showLocationSheet by remember { mutableStateOf(false) }

    val userName = uiState.profile.fullName.ifBlank { "Aarav" }.substringBefore(" ")
    val recommendedJobs = remember(uiState.allJobs) {
        uiState.allJobs.filter { it.isRecommended }.take(5)
    }
    val nearbyJobs = remember(uiState.allJobs, uiState.profile.currentCity) {
        val city = uiState.profile.currentCity
        val cityMatches = uiState.allJobs.filter { it.city.equals(city, ignoreCase = true) }
        (if (cityMatches.isNotEmpty()) cityMatches else uiState.allJobs).sortedBy { it.distanceKm }.take(4)
    }
    val recentJobs = remember(uiState.allJobs) {
        uiState.allJobs.sortedBy { it.postedDaysAgo }.take(4)
    }
    val matchingProfileJobs = remember(uiState.allJobs, uiState.profile) {
        val cat = uiState.profile.preferredJobCategory
        val matches = uiState.allJobs.filter {
            it.category.equals(cat, ignoreCase = true) ||
                it.isFresherFriendly == (uiState.profile.workExperience == "Fresher")
        }
        matches.take(4)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Header + Search Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0F4CD4), BrandBlue)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenProfile() }
                        ) {
                            Surface(
                                color = PureWhite,
                                shape = CircleShape,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = userName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BrandBlue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "${strings.helloPrefix}, $userName!",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PureWhite
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showLocationSheet = true }
                                        .padding(vertical = 2.dp)
                                        .testTag("home_location_selector")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Location",
                                        tint = Color(0xFFA7F3D0),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${uiState.profile.locality}, ${uiState.profile.currentCity}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureWhite.copy(alpha = 0.92f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNotificationCount > 0) {
                                        Badge(containerColor = BrandAmber) {
                                            Text("${uiState.unreadNotificationCount}")
                                        }
                                    }
                                }
                            ) {
                                Surface(
                                    color = PureWhite.copy(alpha = 0.18f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Notifications,
                                            contentDescription = "Notifications",
                                            tint = PureWhite
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Search Card
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            OutlinedTextField(
                                value = localSearchText,
                                onValueChange = { localSearchText = it },
                                placeholder = {
                                    Text(
                                        strings.searchPlaceholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = BrandBlue
                                    )
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = OutlineSubtle,
                                    focusedBorderColor = BrandBlue
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_search_input")
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = SoftSurface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, OutlineSubtle),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clickable { showLocationSheet = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = BrandGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = uiState.profile.currentCity,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    color = BrandBlueContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clickable { onOpenFilters() }
                                        .testTag("home_filter_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Filled.Tune,
                                            contentDescription = "Filters",
                                            tint = BrandBlue
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onSearchSubmit(localSearchText) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("home_search_button")
                                ) {
                                    Text(strings.searchButton)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Hero Banner + Resume/Alerts Shortcuts
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, OutlineSubtle)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = "Verified Jobs Banner",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Surface(
                            color = BrandGreen,
                            shape = RoundedCornerShape(bottomEnd = 14.dp),
                            modifier = Modifier.align(Alignment.TopStart)
                        ) {
                            Text(
                                text = "100% VERIFIED HIRING",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenResumeBuilder,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Build PDF Resume", maxLines = 1)
                        }
                        Button(
                            onClick = onOpenJobAlerts,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
                        ) {
                            Icon(
                                Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Job Alerts", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Quick Categories (15 Categories)
        item {
            SectionHeader(
                title = strings.quickCategories,
                actionText = "See All",
                onAction = onOpenSearch
            )
            Spacer(modifier = Modifier.height(10.dp))
            val firstRow = JobSeedData.allCategories.take(8)
            val secondRow = JobSeedData.allCategories.drop(8)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(firstRow) { category ->
                        CategoryChipCard(
                            category = category,
                            onClick = { onSelectCategory(category) }
                        )
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(secondRow) { category ->
                        CategoryChipCard(
                            category = category,
                            onClick = { onSelectCategory(category) }
                        )
                    }
                }
            }
        }

        // Job Preference Shortcuts (6 shortcuts)
        item {
            SectionHeader(title = strings.jobPreferences)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(JobSeedData.preferenceShortcuts) { pref ->
                    Surface(
                        color = BrandBlueContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrandBlue.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .clickable { onSelectPreference(pref) }
                            .testTag("pref_shortcut_$pref")
                    ) {
                        Text(
                            text = pref,
                            style = MaterialTheme.typography.labelLarge,
                            color = BrandBlue,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Recommended Jobs
        item {
            SectionHeader(
                title = strings.recommendedJobs,
                actionText = "View All",
                onAction = onOpenSearch
            )
        }
        items(recommendedJobs, key = { "rec_${it.id}" }) { job ->
            KaamSetuJobCard(
                job = job,
                isSaved = uiState.savedJobIds.contains(job.id),
                isApplied = uiState.isJobApplied(job.id),
                applyButtonText = strings.applyNow,
                appliedLabelText = strings.appliedLabel,
                onCardClick = { onOpenJobDetail(job.id) },
                onApplyClick = { onApplyJob(job.id) },
                onToggleSave = { onToggleSaveJob(job.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Top Companies Hiring
        item {
            SectionHeader(title = strings.topCompanies)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(JobSeedData.topCompanies) { company ->
                    val matchingJob = uiState.allJobs.firstOrNull { it.companyName == company }
                    val colorHex = matchingJob?.companyLogoColorHex ?: 0xFF155EEF
                    val initials = matchingJob?.companyInitials ?: company.take(2).uppercase()
                    val count = uiState.allJobs.count { it.companyName == company }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, OutlineSubtle),
                        modifier = Modifier
                            .width(126.dp)
                            .clickable { onSelectCompany(company) }
                            .testTag("company_card_$company")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CompanyAvatarBadge(initials = initials, colorHex = colorHex, size = 44.dp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = company,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$count Openings",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandGreen
                            )
                        }
                    }
                }
            }
        }

        // Jobs Near You
        item {
            SectionHeader(
                title = "${strings.jobsNearYou} (${uiState.profile.currentCity})",
                actionText = "Explore",
                onAction = onOpenSearch
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(nearbyJobs, key = { "near_${it.id}" }) { job ->
                    KaamSetuJobCard(
                        job = job,
                        isSaved = uiState.savedJobIds.contains(job.id),
                        isApplied = uiState.isJobApplied(job.id),
                        applyButtonText = strings.applyNow,
                        appliedLabelText = strings.appliedLabel,
                        onCardClick = { onOpenJobDetail(job.id) },
                        onApplyClick = { onApplyJob(job.id) },
                        onToggleSave = { onToggleSaveJob(job.id) },
                        modifier = Modifier.width(305.dp)
                    )
                }
            }
        }

        // Recently Posted Jobs
        item {
            SectionHeader(
                title = strings.recentJobs,
                actionText = "All Latest",
                onAction = onOpenSearch
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(recentJobs, key = { "recent_${it.id}" }) { job ->
                    CompactJobMiniCard(
                        job = job,
                        onClick = { onOpenJobDetail(job.id) }
                    )
                }
            }
        }

        // Jobs Matching Your Profile
        item {
            SectionHeader(
                title = strings.matchingProfile,
                actionText = "View All",
                onAction = onOpenSearch
            )
        }
        items(matchingProfileJobs, key = { "match_${it.id}" }) { job ->
            KaamSetuJobCard(
                job = job,
                isSaved = uiState.savedJobIds.contains(job.id),
                isApplied = uiState.isJobApplied(job.id),
                applyButtonText = strings.applyNow,
                appliedLabelText = strings.appliedLabel,
                onCardClick = { onOpenJobDetail(job.id) },
                onApplyClick = { onApplyJob(job.id) },
                onToggleSave = { onToggleSaveJob(job.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    if (showLocationSheet) {
        CitySelectorBottomSheet(
            currentCity = uiState.profile.currentCity,
            currentLocality = uiState.profile.locality,
            onDismiss = { showLocationSheet = false },
            onSelect = { city, locality -> onChangeLocation(city, locality) }
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CategoryChipCard(
    category: String,
    onClick: () -> Unit
) {
    val (icon, tint) = categoryVisuals(category)
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier
            .width(104.dp)
            .clickable(onClick = onClick)
            .testTag("category_card_$category")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = tint.copy(alpha = 0.12f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = category,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = category,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactJobMiniCard(
    job: JobListing,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = Modifier
            .width(240.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CompanyAvatarBadge(
                    initials = job.companyInitials,
                    colorHex = job.companyLogoColorHex,
                    size = 38.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.companyName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = job.postedDateDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandGreen
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = job.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = job.salaryDisplay,
                style = MaterialTheme.typography.labelLarge,
                color = BrandBlue
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${job.locality}, ${job.city}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun categoryVisuals(category: String): Pair<ImageVector, Color> = when (category) {
    "Delivery Jobs" -> Icons.Filled.DeliveryDining to BrandBlue
    "Data Entry" -> Icons.Filled.Keyboard to Color(0xFF0284C7)
    "Telecaller" -> Icons.Filled.HeadsetMic to Color(0xFF7C3AED)
    "Sales" -> Icons.Filled.TrendingUp to BrandGreen
    "Back Office" -> Icons.Filled.BusinessCenter to Color(0xFF2563EB)
    "Receptionist" -> Icons.Filled.Badge to Color(0xFFDB2777)
    "Accountant" -> Icons.Filled.AccountBalance to Color(0xFF0D9488)
    "Driver" -> Icons.Filled.DirectionsCar to Color(0xFFD97706)
    "Warehouse" -> Icons.Filled.Inventory2 to Color(0xFFEA580C)
    "Cook/Chef" -> Icons.Filled.Restaurant to Color(0xFFDC2626)
    "Security Guard" -> Icons.Filled.Security to Color(0xFF334155)
    "Customer Support" -> Icons.Filled.SupportAgent to BrandBlue
    "Beautician" -> Icons.Filled.FaceRetouchingNatural to Color(0xFFE11D48)
    "Nurse" -> Icons.Filled.LocalHospital to BrandGreen
    "IT Jobs" -> Icons.Filled.Computer to Color(0xFF4F46E5)
    else -> Icons.Filled.WorkOutline to BrandBlue
}

// SCREEN 07 – JOB SEARCH RESULTS
@Composable
fun JobSearchResultsScreen(
    uiState: KaamSetuUiState,
    onQueryChange: (String) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onOpenFilters: () -> Unit,
    onClearFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenJobDetail: (String) -> Unit,
    onApplyJob: (String) -> Unit,
    onToggleSaveJob: (String) -> Unit
) {
    val strings = AppStrings.forLanguage(uiState.settings.language)
    val allMatched = uiState.filteredJobs
    val visibleList = remember(allMatched, uiState.visibleSearchCount) {
        allMatched.take(uiState.visibleSearchCount)
    }
    val hasMore = visibleList.size < allMatched.size
    val listState = rememberLazyListState()

    val reachedBottom by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= (visibleList.size - 1).coerceAtLeast(0)
        }
    }

    LaunchedEffect(reachedBottom, hasMore) {
        if (reachedBottom && hasMore) {
            onLoadMore()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftSurface)
    ) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onQueryChange,
                        placeholder = { Text(strings.searchPlaceholder, maxLines = 1) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_results_input")
                    )

                    BadgedBox(
                        badge = {
                            val activeCount = uiState.filters.activeCount()
                            if (activeCount > 0) {
                                Badge(containerColor = BrandBlue) {
                                    Text("$activeCount")
                                }
                            }
                        }
                    ) {
                        Surface(
                            color = BrandBlueContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(52.dp)
                                .clickable { onOpenFilters() }
                                .testTag("search_open_filters")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "Advanced Filters",
                                    tint = BrandBlue
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sort Options
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SortOption.entries) { option ->
                        FilterChip(
                            selected = uiState.sortOption == option,
                            onClick = { onSortChange(option) },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlueContainer,
                                selectedLabelColor = BrandBlue
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${allMatched.size} Verified Jobs Available",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrandGreen
                    )
                    if (uiState.filters.activeCount() > 0 || uiState.searchQuery.isNotBlank()) {
                        TextButton(onClick = onClearFilters) {
                            Text("Reset All")
                        }
                    }
                }
            }
        }

        if (allMatched.isEmpty()) {
            EmptyStateView(
                title = "No matching jobs found",
                subtitle = "Try clearing a few filters or searching a nearby city in India.",
                ctaLabel = "Clear Filters",
                onCtaClick = onClearFilters,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(visibleList, key = { it.id }) { job ->
                    KaamSetuJobCard(
                        job = job,
                        isSaved = uiState.savedJobIds.contains(job.id),
                        isApplied = uiState.isJobApplied(job.id),
                        applyButtonText = strings.applyNow,
                        appliedLabelText = strings.appliedLabel,
                        onCardClick = { onOpenJobDetail(job.id) },
                        onApplyClick = { onApplyJob(job.id) },
                        onToggleSave = { onToggleSaveJob(job.id) }
                    )
                }

                if (hasMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(onClick = onLoadMore) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Load More Jobs (${allMatched.size - visibleList.size} remaining)")
                            }
                        }
                    }
                }
            }
        }
    }
}

// SCREEN 08 – ADVANCED JOB FILTERS (14 FILTERS)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedFiltersScreen(
    currentFilters: JobFilters,
    allJobs: List<JobListing>,
    onBack: () -> Unit,
    onApplyFilters: (JobFilters) -> Unit
) {
    var draft by remember(currentFilters) { mutableStateOf(currentFilters) }

    val matchingPreviewCount by remember(draft, allJobs) {
        derivedStateOf {
            allJobs.count { job ->
                (draft.location == "All Cities" || job.city.equals(draft.location, ignoreCase = true)) &&
                    job.distanceKm <= draft.maxDistanceKm &&
                    job.salaryMax >= draft.minSalary &&
                    (draft.category == "All" || job.category.equals(draft.category, ignoreCase = true)) &&
                    (draft.experience == "Any" || job.experienceRequired.equals(draft.experience, ignoreCase = true)) &&
                    (draft.education == "Any" || job.educationRequired.equals(draft.education, ignoreCase = true)) &&
                    (draft.jobType == "Any" || job.jobType.equals(draft.jobType, ignoreCase = true)) &&
                    (!draft.workFromHomeOnly || job.isWorkFromHome) &&
                    (draft.genderPreference == "Any" || job.genderPreference == "Any" || job.genderPreference.equals(draft.genderPreference, ignoreCase = true)) &&
                    (draft.companyType == "Any" || job.companyType.equals(draft.companyType, ignoreCase = true)) &&
                    (draft.shiftTiming == "Any" || job.shiftTiming.equals(draft.shiftTiming, ignoreCase = true)) &&
                    when (draft.fresherOrExperienced) {
                        "Fresher" -> job.isFresherFriendly
                        "Experienced" -> !job.isFresherFriendly
                        else -> true
                    } &&
                    (!draft.immediateJoiningOnly || job.isImmediateJoining) &&
                    (!draft.verifiedOnly || job.isVerified)
            }
        }
    }

    val selectedLabels = buildList {
        if (draft.location != "All Cities") add(draft.location)
        if (draft.maxDistanceKm < 50) add("≤ ${draft.maxDistanceKm} km")
        if (draft.minSalary > 0) add("₹${draft.minSalary / 1000}k+")
        if (draft.category != "All") add(draft.category)
        if (draft.experience != "Any") add(draft.experience)
        if (draft.education != "Any") add(draft.education)
        if (draft.jobType != "Any") add(draft.jobType)
        if (draft.workFromHomeOnly) add("WFH")
        if (draft.genderPreference != "Any") add(draft.genderPreference)
        if (draft.companyType != "Any") add(draft.companyType)
        if (draft.shiftTiming != "Any") add(draft.shiftTiming)
        if (draft.fresherOrExperienced != "Any") add(draft.fresherOrExperienced)
        if (draft.immediateJoiningOnly) add("Immediate")
        if (draft.verifiedOnly) add("Verified")
    }

    Scaffold(
        containerColor = SoftSurface,
        topBar = {
            KaamSetuTopBar(
                title = "Advanced Filters",
                onBack = onBack,
                actions = {
                    TextButton(
                        onClick = { draft = JobFilters() },
                        modifier = Modifier.testTag("clear_all_filters_button")
                    ) {
                        Text("Clear All")
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = PureWhite, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { draft = JobFilters() },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Reset")
                    }
                    Button(
                        onClick = { onApplyFilters(draft) },
                        modifier = Modifier
                            .weight(2f)
                            .height(50.dp)
                            .testTag("apply_filters_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Apply Filters ($matchingPreviewCount Jobs)")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedLabels.isNotEmpty()) {
                Column {
                    Text("Selected Filters (${selectedLabels.size})", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedLabels.forEach { tag ->
                            Surface(
                                color = BrandBlueContainer,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandBlue,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = OutlineSubtle)
            }

            // 1. Location
            FilterChipGroup(
                title = "1. Location (City)",
                options = JobSeedData.indianCities,
                selected = draft.location,
                onSelect = { draft = draft.copy(location = it) }
            )

            // 2. Distance
            FilterChipGroup(
                title = "2. Distance Radius",
                options = listOf("5 km", "10 km", "25 km", "Any"),
                selected = when (draft.maxDistanceKm) {
                    5 -> "5 km"
                    10 -> "10 km"
                    25 -> "25 km"
                    else -> "Any"
                },
                onSelect = {
                    val dist = when (it) {
                        "5 km" -> 5
                        "10 km" -> 10
                        "25 km" -> 25
                        else -> 50
                    }
                    draft = draft.copy(maxDistanceKm = dist)
                }
            )

            // 3. Salary Range
            FilterChipGroup(
                title = "3. Monthly Salary Range",
                options = listOf("Any", "₹15,000+", "₹20,000+", "₹25,000+", "₹30,000+"),
                selected = when (draft.minSalary) {
                    15000 -> "₹15,000+"
                    20000 -> "₹20,000+"
                    25000 -> "₹25,000+"
                    30000 -> "₹30,000+"
                    else -> "Any"
                },
                onSelect = {
                    val minSal = when (it) {
                        "₹15,000+" -> 15000
                        "₹20,000+" -> 20000
                        "₹25,000+" -> 25000
                        "₹30,000+" -> 30000
                        else -> 0
                    }
                    draft = draft.copy(minSalary = minSal)
                }
            )

            // 4. Job Category
            FilterChipGroup(
                title = "4. Job Category",
                options = listOf("All") + JobSeedData.allCategories,
                selected = draft.category,
                onSelect = { draft = draft.copy(category = it) }
            )

            // 5. Experience
            FilterChipGroup(
                title = "5. Experience",
                options = listOf("Any", "Fresher", "0-1 Year", "1-3 Years", "3-5 Years"),
                selected = draft.experience,
                onSelect = { draft = draft.copy(experience = it) }
            )

            // 6. Education
            FilterChipGroup(
                title = "6. Education",
                options = listOf("Any", "Below 10th", "10th Pass", "12th Pass", "Diploma", "Graduate"),
                selected = draft.education,
                onSelect = { draft = draft.copy(education = it) }
            )

            // 7. Full Time / Part Time
            FilterChipGroup(
                title = "7. Job Type",
                options = listOf("Any", "Full Time", "Part Time"),
                selected = draft.jobType,
                onSelect = { draft = draft.copy(jobType = it) }
            )

            // 8. Work From Home
            FilterToggleRow(
                title = "8. Work From Home Only",
                subtitle = "Show remote & home-based roles",
                checked = draft.workFromHomeOnly,
                onCheckedChange = { draft = draft.copy(workFromHomeOnly = it) }
            )

            // 9. Gender Preference
            FilterChipGroup(
                title = "9. Gender Preference",
                options = listOf("Any", "Male", "Female"),
                selected = draft.genderPreference,
                onSelect = { draft = draft.copy(genderPreference = it) }
            )

            // 10. Company Type
            FilterChipGroup(
                title = "10. Company Type",
                options = listOf("Any", "MNC", "Startup", "Indian Conglomerate", "Local Business"),
                selected = draft.companyType,
                onSelect = { draft = draft.copy(companyType = it) }
            )

            // 11. Shift Timing
            FilterChipGroup(
                title = "11. Shift Timing",
                options = listOf("Any", "Day Shift", "Night Shift", "Rotational", "Flexible"),
                selected = draft.shiftTiming,
                onSelect = { draft = draft.copy(shiftTiming = it) }
            )

            // 12. Fresher / Experienced
            FilterChipGroup(
                title = "12. Career Level",
                options = listOf("Any", "Fresher", "Experienced"),
                selected = draft.fresherOrExperienced,
                onSelect = { draft = draft.copy(fresherOrExperienced = it) }
            )

            // 13. Immediate Joining
            FilterToggleRow(
                title = "13. Immediate Joining",
                subtitle = "Hiring candidates ready to start this week",
                checked = draft.immediateJoiningOnly,
                onCheckedChange = { draft = draft.copy(immediateJoiningOnly = it) }
            )

            // 14. Verified Jobs
            FilterToggleRow(
                title = "14. Verified Jobs Only",
                subtitle = "KYC-checked employers & genuine HR contacts",
                checked = draft.verifiedOnly,
                onCheckedChange = { draft = draft.copy(verifiedOnly = it) }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterChipGroup(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                val isSelected = opt == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(opt) },
                    label = { Text(opt) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandBlueContainer,
                        selectedLabelColor = BrandBlue
                    )
                )
            }
        }
    }
}

@Composable
private fun FilterToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, OutlineSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
