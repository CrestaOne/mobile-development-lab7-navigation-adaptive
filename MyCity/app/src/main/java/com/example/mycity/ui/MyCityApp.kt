package com.example.mycity.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mycity.R
import com.example.mycity.data.LocalPlacesDataProvider
import com.example.mycity.data.Place
import com.example.mycity.data.PlaceCategory
import com.example.mycity.ui.theme.MyCityTheme

private const val CATEGORY_PREFIX = "category/"
private const val PLACE_PREFIX = "place/"
private val START_ROUTE = CATEGORY_PREFIX + PlaceCategory.RESTAURANTS.name

private fun categoryRoute(category: PlaceCategory) = CATEGORY_PREFIX + category.name
private fun placeRoute(place: Place) = PLACE_PREFIX + place.id

/**
 * Корневой UI приложения. Состояние читается из ViewModel, события передаются
 * вверх; выбор навигационного паттерна зависит только от WindowWidthSizeClass.
 */
@Composable
fun MyCityApp(
    windowWidthSizeClass: WindowWidthSizeClass,
    viewModel: MyCityViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (windowWidthSizeClass == WindowWidthSizeClass.Expanded) {
        MyCityExpandedLayout(
            uiState = uiState,
            onCategorySelected = viewModel::onCategorySelected,
            onPlaceSelected = viewModel::onPlaceSelected
        )
    } else {
        MyCityCompactLayout(
            uiState = uiState,
            isMedium = windowWidthSizeClass == WindowWidthSizeClass.Medium,
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyCityCompactLayout(
    uiState: MyCityUiState,
    isMedium: Boolean,
    viewModel: MyCityViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isDetails = currentRoute?.startsWith(PLACE_PREFIX) == true
    val screenTitle = if (isDetails) R.string.details_title else uiState.selectedCategory.titleRes
    val navigateBack: () -> Unit = {
        viewModel.clearSelectedPlace()
        navController.popBackStack()
    }

    BackHandler(enabled = isDetails, onBack = navigateBack)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(screenTitle)) },
                navigationIcon = {
                    if (isDetails) {
                        IconButton(onClick = navigateBack) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back_button)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            if (!isDetails && !isMedium) {
                MyCityBottomBar(
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = { category ->
                        viewModel.onCategorySelected(category)
                        navController.navigateToCategory(category)
                    }
                )
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (isMedium && !isDetails) {
                MyCityNavigationRail(
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = { category ->
                        viewModel.onCategorySelected(category)
                        navController.navigateToCategory(category)
                    }
                )
            }
            NavHost(
                navController = navController,
                startDestination = START_ROUTE,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                composable(route = "$CATEGORY_PREFIX{categoryName}") { entry ->
                    val categoryName = entry.arguments?.getString("categoryName")
                    val category = PlaceCategory.entries.firstOrNull { it.name == categoryName }
                        ?: PlaceCategory.RESTAURANTS
                    LaunchedEffect(category) {
                        viewModel.onCategorySelected(category)
                    }
                    CategoryPlacesScreen(
                        category = category,
                        places = LocalPlacesDataProvider.placesFor(category),
                        selectedPlaceId = null,
                        onPlaceClick = { place ->
                            viewModel.onPlaceSelected(place)
                            navController.navigate(placeRoute(place))
                        }
                    )
                }
                composable(route = "$PLACE_PREFIX{placeId}") { entry ->
                    val placeId = entry.arguments?.getString("placeId").orEmpty()
                    LaunchedEffect(placeId) {
                        viewModel.onPlaceSelectedById(placeId)
                    }
                    val place = uiState.selectedPlace
                        ?: LocalPlacesDataProvider.findPlace(placeId)
                    if (place != null) {
                        PlaceDetailsContent(
                            place = place,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

private fun NavHostController.navigateToCategory(category: PlaceCategory) {
    navigate(categoryRoute(category)) {
        popUpTo(START_ROUTE) {
            inclusive = false
        }
        launchSingleTop = true
    }
}

@Composable
private fun MyCityBottomBar(
    selectedCategory: PlaceCategory,
    onCategorySelected: (PlaceCategory) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        PlaceCategory.entries.forEach { category ->
            NavigationBarItem(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                icon = {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null
                    )
                },
                label = {
                    Text(
                        text = stringResource(category.shortTitleRes),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

@Composable
private fun MyCityNavigationRail(
    selectedCategory: PlaceCategory,
    onCategorySelected: (PlaceCategory) -> Unit
) {
    NavigationRail(
        modifier = Modifier.fillMaxHeight(),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        header = {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationCity,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    ) {
        PlaceCategory.entries.forEach { category ->
            NavigationRailItem(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                icon = {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = stringResource(category.titleRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(category.shortTitleRes),
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyCityExpandedLayout(
    uiState: MyCityUiState,
    onCategorySelected: (PlaceCategory) -> Unit,
    onPlaceSelected: (Place) -> Unit
) {
    val selectedCategory = uiState.selectedCategory
    val places = LocalPlacesDataProvider.placesFor(selectedCategory)
    PermanentNavigationDrawer(
        drawerContent = {
            PermanentDrawerSheet(
                modifier = Modifier.width(260.dp),
                drawerContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationCity,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.app_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    PlaceCategory.entries.forEach { category ->
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = stringResource(category.titleRes),
                                    fontWeight = if (category == selectedCategory) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    }
                                )
                            },
                            selected = category == selectedCategory,
                            onClick = { onCategorySelected(category) },
                            icon = {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = null
                                )
                            },
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.guide_summary),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxHeight()
            ) {
                CategoryPlacesScreen(
                    category = selectedCategory,
                    places = places,
                    selectedPlaceId = uiState.selectedPlace?.id,
                    onPlaceClick = onPlaceSelected
                )
            }
            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Box(
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
            ) {
                val selectedPlace = uiState.selectedPlace
                if (selectedPlace != null) {
                    PlaceDetailsContent(
                        place = selectedPlace,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    EmptyDetailsPane()
                }
            }
        }
    }
}

@Composable
private fun CategoryPlacesScreen(
    category: PlaceCategory,
    places: List<Place>,
    selectedPlaceId: String?,
    onPlaceClick: (Place) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = 4.dp
            )
        ) {
            Text(
                text = stringResource(category.titleRes),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(category.taglineRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 240.dp),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = places, key = { it.id }) { place ->
                PlaceCard(
                    place = place,
                    isSelected = place.id == selectedPlaceId,
                    onClick = { onPlaceClick(place) }
                )
            }
        }
    }
}

@Composable
private fun PlaceCard(
    place: Place,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = borderColor
        )
    ) {
        Box {
            Image(
                painter = painterResource(place.imageRes),
                contentDescription = stringResource(
                    R.string.place_photo_description,
                    stringResource(place.nameRes)
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            )
            RatingBadge(
                rating = place.rating,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(place.nameRes),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(place.summaryRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(place.addressRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.open_details),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun RatingBadge(
    rating: Double,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0xCC263238),
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Color(0xFFFFD166),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = stringResource(R.string.rating_format, rating),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PlaceDetailsContent(
    place: Place,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
        ) {
            Image(
                painter = painterResource(place.imageRes),
                contentDescription = stringResource(
                    R.string.place_photo_description,
                    stringResource(place.nameRes)
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = categoryIcon(place.category),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(13.dp)
                        .size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(place.category.titleRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(place.nameRes),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Color(0xFFE0A100),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.rating_format, place.rating),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "•",
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(place.category.taglineRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column {
            Text(
                text = stringResource(R.string.about_place),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(place.summaryRes),
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 26.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.address_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
                    )
                    Text(
                        text = stringResource(place.addressRes),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun EmptyDetailsPane() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Icon(
                imageVector = Icons.Filled.LocationCity,
                contentDescription = null,
                modifier = Modifier
                    .padding(22.dp)
                    .size(46.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.empty_details),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun categoryIcon(category: PlaceCategory): ImageVector = when (category) {
    PlaceCategory.RESTAURANTS -> Icons.Filled.Restaurant
    PlaceCategory.PARKS -> Icons.Filled.Park
    PlaceCategory.COFFEE -> Icons.Filled.LocalCafe
    PlaceCategory.CINEMAS -> Icons.Filled.Movie
    PlaceCategory.SHOPPING -> Icons.Filled.ShoppingBag
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun MyCityCompactPreview() {
    MyCityTheme {
        Surface {
            CategoryPlacesScreen(
                category = PlaceCategory.PARKS,
                places = LocalPlacesDataProvider.placesFor(PlaceCategory.PARKS),
                selectedPlaceId = null,
                onPlaceClick = {}
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 900, heightDp = 700)
@Composable
private fun MyCityExpandedPreview() {
    MyCityTheme {
        MyCityExpandedLayout(
            uiState = MyCityUiState(
                selectedCategory = PlaceCategory.PARKS,
                selectedPlace = LocalPlacesDataProvider.placesFor(PlaceCategory.PARKS).first()
            ),
            onCategorySelected = {},
            onPlaceSelected = {}
        )
    }
}
