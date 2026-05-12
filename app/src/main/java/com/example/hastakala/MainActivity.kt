package com.example.hastakala

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hastakala.data.SaleEntity
import com.example.hastakala.data.StatItem
import com.example.hastakala.ui.theme.HastaKalaTheme
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener

// Technical Specification Colors (Earthy/Artisan)
val BackgroundColor = Color(0xFFF9F6F2)
val PrimaryGreen = Color(0xFF8E9775)
val LightSage = Color(0xFFEFF1E8)
val EarthBrown = Color(0xFF6D4C41)
val AccentColor = Color(0xFFD4A373)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HastaKalaTheme {
                val navController = rememberNavController()
                val viewModel: SaleViewModel = viewModel()
                
                Box(modifier = Modifier.fillMaxSize().background(BackgroundColor)) {
                    NavHost(
                        navController = navController,
                        startDestination = "add_sale",
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable("add_sale") { AddSaleScreen(viewModel) }
                        composable("analytics") { AnalyticsScreen(viewModel) }
                    }
                    
                    // Floating Pill Navigation Bar with Stack Management
                    FloatingNavBar(
                        navController = navController, 
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingNavBar(navController: NavHostController, modifier: Modifier = Modifier) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Surface(
        modifier = modifier.height(64.dp).wrapContentWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NavButton(
                selected = currentRoute == "add_sale",
                icon = Icons.Default.AddCircle,
                label = "ADD",
                onClick = { 
                    navController.navigate("add_sale") { 
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    } 
                }
            )
            NavButton(
                selected = currentRoute == "analytics",
                icon = Icons.Default.BarChart,
                label = "GRAPH",
                onClick = { 
                    navController.navigate("analytics") { 
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    } 
                }
            )
        }
    }
}

@Composable
fun NavButton(selected: Boolean, icon: ImageVector, label: String, onClick: () -> Unit) {
    val containerColor = if (selected) PrimaryGreen else Color.Transparent
    val contentColor = if (selected) Color.White else Color.Gray
    
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        modifier = Modifier.height(48.dp).padding(horizontal = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, color = contentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
fun AddSaleScreen(viewModel: SaleViewModel) {
    val recentSales by viewModel.recentSales.collectAsState()
    var selectedItem by remember { mutableStateOf("Bag") }
    var selectedColor by remember { mutableStateOf("Natural") }
    var price by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            HeaderSection("New Sale")
            Spacer(modifier = Modifier.height(24.dp))

            Text("PRODUCT CATEGORY", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            ProductList(selectedItem) { selectedItem = it }

            Spacer(modifier = Modifier.height(24.dp))

            Text("COLOR STYLE", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            ColorGrid(selectedColor) { selectedColor = it }

            Spacer(modifier = Modifier.height(24.dp))

            Text("PRICE (₹)", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            
            // Fixed styling for line 181 compatibility
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                placeholder = { Text("₹ 0.00", color = Color.LightGray) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    price.toDoubleOrNull()?.let {
                        viewModel.insertSale(selectedItem, selectedColor, it)
                        price = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("SAVE SALE", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text("RECENT TRANSACTIONS", style = MaterialTheme.typography.labelMedium, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(recentSales) { sale ->
            TransactionRow(sale)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun AnalyticsScreen(viewModel: SaleViewModel) {
    val totalOverall by viewModel.totalIncomeOverall.collectAsState()
    val totalWeek by viewModel.totalIncomeWeek.collectAsState()
    val totalMonth by viewModel.totalIncomeMonth.collectAsState()
    val salesByItem by viewModel.salesByItem.collectAsState()
    val salesByColor by viewModel.salesByColor.collectAsState()
    val selectedProduct by viewModel.selectedProductForBreakdown.collectAsState()
    val colorBreakdown by viewModel.colorBreakdownForProduct.collectAsState()
    val insights by viewModel.insights.collectAsState()
    val recentSales by viewModel.recentSales.collectAsState()

    var filterType by remember { mutableStateOf("OVERALL") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        item {
            HeaderSection("Analytics")
            Spacer(modifier = Modifier.height(16.dp))

            // Income Card
            IncomeCard(
                amount = when (filterType) {
                    "WEEKLY" -> totalWeek
                    "MONTHLY" -> totalMonth
                    else -> totalOverall
                },
                filterType = filterType,
                onFilterChange = { filterType = it }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Sales Distribution Card
            SalesDistributionCard(
                selectedProduct = selectedProduct,
                salesByItem = salesByItem,
                salesByColor = salesByColor,
                colorBreakdown = colorBreakdown,
                onProductSelect = { viewModel.selectProductForBreakdown(it) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Smart Insight Card
            AIInsightsCard(insights, onRefresh = { viewModel.refreshInsights() })

            Spacer(modifier = Modifier.height(24.dp))
            Text("RECENT TRANSACTIONS", style = MaterialTheme.typography.labelMedium, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(recentSales) { sale ->
            TransactionRow(sale)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun HeaderSection(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("Hasta-Kala", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif), color = EarthBrown, fontWeight = FontWeight.Bold)
            Text("ARTISAN REGISTRY", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif), color = PrimaryGreen)
    }
}

@Composable
fun ProductList(selected: String, onSelect: (String) -> Unit) {
    val items = listOf("Bag", "Keychain", "Wall Hanging", "Coaster", "Jewelry")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { item ->
            val isSelected = selected == item
            Surface(
                onClick = { onSelect(item) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) LightSage else Color.White,
                border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else Color(0xFFEEEEEE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item, color = EarthBrown, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                    // Corrected icon to Tag icon
                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = if (isSelected) PrimaryGreen else Color.LightGray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun ColorGrid(selected: String, onSelect: (String) -> Unit) {
    val colors = listOf(
        "Red" to Color.Red, "Blue" to Color.Blue, "Green" to Color(0xFF4CAF50),
        "Yellow" to Color.Yellow, "Pink" to Color(0xFFFFC0CB), "Natural" to Color(0xFFD2B48C)
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (name, color) ->
                    val isSelected = selected == name
                    Surface(
                        onClick = { onSelect(name) },
                        modifier = Modifier.weight(1f).height(80.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) LightSage else Color.White,
                        border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else Color(0xFFEEEEEE))
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Box(modifier = Modifier.size(16.dp).background(color, CircleShape))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(name.uppercase(), fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IncomeCard(amount: Double, filterType: String, onFilterChange: (String) -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, border = BorderStroke(1.dp, Color(0xFFEEEEEE))) {
        Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
            Text("TOTAL INCOME", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Row(verticalAlignment = Alignment.Bottom) {
                Text("₹${amount.toInt()}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = EarthBrown, fontFamily = FontFamily.Serif)
                Spacer(modifier = Modifier.width(8.dp))
                Text("earned", color = Color.Gray, modifier = Modifier.padding(bottom = 6.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("OVERALL", "WEEKLY", "MONTHLY").forEach { type ->
                    val isSel = filterType == type
                    Surface(
                        onClick = { onFilterChange(type) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSel) EarthBrown else BackgroundColor,
                        modifier = Modifier.weight(1f).height(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(type, fontSize = 10.sp, color = if (isSel) Color.White else Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalesDistributionCard(
    selectedProduct: String?,
    salesByItem: List<StatItem>,
    salesByColor: List<StatItem>,
    colorBreakdown: List<StatItem>,
    onProductSelect: (String?) -> Unit
) {
    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, border = BorderStroke(1.dp, Color(0xFFEEEEEE))) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DonutLarge, contentDescription = null, tint = EarthBrown, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sales Distribution", fontWeight = FontWeight.Bold, color = EarthBrown)
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // Overview Toggle
            Surface(
                onClick = { onProductSelect(null) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(24.dp),
                color = if (selectedProduct == null) PrimaryGreen else LightSage
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("OVERVIEW: ALL PRODUCTS", color = if (selectedProduct == null) Color.White else PrimaryGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Product Filter Chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Bag", "Keychain", "Wall Hanging", "Coaster", "Jewelry").forEach { item ->
                    val isSel = selectedProduct == item
                    Text(
                        text = item.uppercase(),
                        fontSize = 8.sp,
                        color = if (isSel) PrimaryGreen else Color.Gray,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.clickable { onProductSelect(item) }.padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (selectedProduct == null) {
                Row(modifier = Modifier.fillMaxWidth().height(180.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("CATEGORIES", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        PieChartView(data = salesByItem, useCategoryColors = true)
                    }
                    VerticalDivider(modifier = Modifier.fillMaxHeight().padding(vertical = 20.dp), color = Color.LightGray.copy(alpha = 0.5f))
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("OVERALL COLORS", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        PieChartView(data = salesByColor, useColorMapping = true)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                CustomLegend(salesByItem)
            } else {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("COLOR BREAKDOWN FOR $selectedProduct", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    PieChartView(data = colorBreakdown, useColorMapping = true, isLarge = true)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomLegend(items: List<StatItem>) {
    val categoryColors = listOf(Color(0xFFB57231), Color(0xFFD4A373), Color(0xFFE9E3D8), Color(0xFFC5D1B4))
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        maxItemsInEachRow = 2
    ) {
        items.forEachIndexed { index, item ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                Box(modifier = Modifier.size(8.dp).background(categoryColors.getOrElse(index % categoryColors.size) { Color.Gray }, CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
                Text(item.name.uppercase(), fontSize = 8.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun AIInsightsCard(insights: String, onRefresh: () -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFFF2E9E1), border = BorderStroke(1.dp, Color(0xFFE5DBC7))) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SMART INSIGHT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                }
                Icon(
                    Icons.Default.Refresh, 
                    contentDescription = "Refresh", 
                    tint = PrimaryGreen, 
                    modifier = Modifier.size(16.dp).clickable { onRefresh() }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "\"$insights\"",
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = EarthBrown,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("— ARTISAN ASSISTANT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        }
    }
}

@Composable
fun TransactionRow(sale: SaleEntity) {
    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, Color(0xFFEEEEEE))) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).background(LightSage, CircleShape), contentAlignment = Alignment.Center) {
                Text(sale.item.take(1).uppercase(), fontWeight = FontWeight.Bold, color = PrimaryGreen)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(sale.item, fontWeight = FontWeight.Bold, color = EarthBrown)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).background(PrimaryGreen, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(sale.color.uppercase(), fontSize = 10.sp, color = Color.Gray)
                }
            }
            Text("₹${sale.price.toInt()}", fontWeight = FontWeight.Bold, color = EarthBrown, fontFamily = FontFamily.Serif)
        }
    }
}

@Composable
fun PieChartView(data: List<StatItem>, useCategoryColors: Boolean = false, useColorMapping: Boolean = false, isLarge: Boolean = false) {
    if (data.isEmpty()) {
        Box(modifier = Modifier.size(if (isLarge) 200.dp else 120.dp), contentAlignment = Alignment.Center) {
            Text("No data", color = Color.Gray, fontSize = 10.sp)
        }
        return
    }
    
    val categoryColors = listOf(Color(0xFFB57231), Color(0xFFD4A373), Color(0xFFE9E3D8), Color(0xFFC5D1B4))
    val colorMapping = mapOf(
        "Red" to Color.Red,
        "Blue" to Color.Blue,
        "Green" to Color(0xFF4CAF50),
        "Yellow" to Color.Yellow,
        "Pink" to Color(0xFFFFC0CB),
        "Natural" to Color(0xFFD2B48C)
    )

    AndroidView(
        factory = { context ->
            PieChart(context).apply {
                description.isEnabled = false
                isDrawHoleEnabled = true
                setHoleColor(android.graphics.Color.TRANSPARENT)
                holeRadius = 65f
                transparentCircleRadius = 0f
                legend.isEnabled = false
                setDrawEntryLabels(false)
                
                setDrawCenterText(true)
                centerText = "Tap slice"
                setCenterTextColor(EarthBrown.toArgb())
                setCenterTextSize(if (isLarge) 16f else 11f)
                setCenterTextTypeface(android.graphics.Typeface.DEFAULT_BOLD)

                setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                    override fun onValueSelected(e: Entry?, h: Highlight?) {
                        val entry = e as? PieEntry
                        if (entry != null) {
                            centerText = "${entry.label}\n${entry.value.toInt()} sales"
                            invalidate()
                        }
                    }
                    override fun onNothingSelected() {
                        centerText = "Tap slice"
                        invalidate()
                    }
                })
            }
        },
        update = { pieChart ->
            val entries = data.map { PieEntry(it.count.toFloat(), it.name) }
            val dataSet = PieDataSet(entries, "").apply {
                colors = if (useColorMapping) {
                    data.map { (colorMapping[it.name] ?: Color.Gray).toArgb() }
                } else if (useCategoryColors) {
                    categoryColors.map { it.toArgb() }
                } else {
                    listOf(PrimaryGreen.toArgb(), AccentColor.toArgb(), EarthBrown.toArgb())
                }
                setDrawValues(false)
                sliceSpace = 3f
                selectionShift = 5f
            }
            pieChart.data = PieData(dataSet)
            pieChart.highlightValues(null)
            pieChart.invalidate()
        },
        modifier = Modifier.size(if (isLarge) 240.dp else 140.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    HastaKalaTheme {
        val viewModel: SaleViewModel = viewModel()
        AddSaleScreen(viewModel)
    }
}
