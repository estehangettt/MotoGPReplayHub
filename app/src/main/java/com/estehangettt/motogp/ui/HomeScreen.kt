package com.estehangettt.motogp.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.estehangettt.motogp.R
import com.estehangettt.motogp.data.EventResponse
import com.estehangettt.motogp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel(), onEventClick: (EventResponse, Int) -> Unit) {
    val events by viewModel.events.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedEvent by viewModel.selectedEvent.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    
    val accents = LocalAccent.current
    val activeColor = when(selectedCategory) {
        "moto2" -> accents.moto2
        "moto3" -> accents.moto3
        else -> accents.motogp
    }

    val pagerState = rememberPagerState(pageCount = { events.size })

    LaunchedEffect(pagerState.currentPage) {
        if (events.isNotEmpty()) {
            viewModel.setEvent(events[pagerState.currentPage])
        }
    }

    Scaffold(
        bottomBar = { BottomNavBar(activeColor) },
        containerColor = DarkBg
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = activeColor)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues)
            ) {
                // --- TOP BAR ---
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_motogp_logo),
                            contentDescription = "Logo",
                            modifier = Modifier.height(28.dp),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Replay Hub ", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                        Text("Pro", color = activeColor, fontSize = 20.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                    }
                    IconButton(
                        onClick = { }, 
                        modifier = Modifier.size(44.dp).background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(50))
                    ) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search", tint = Color.White)
                    }
                }

                // --- HERO BANNER ---
                if (events.isNotEmpty()) {
                    Box(modifier = Modifier.height(320.dp)) {
                        HorizontalPager(state = pagerState) { page ->
                            HeroCard(event = events[page], activeColor = activeColor)
                        }
                        
                        // Dots Indicator (Dibikin lebih rapi)
                        Row(
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Cuma nampilin 5 dot di tengah biar gak penuh
                            repeat(minOf(events.size, 5)) { iteration ->
                                val isCurrent = pagerState.currentPage == iteration || (pagerState.currentPage > 2 && iteration == 2)
                                Box(
                                    modifier = Modifier
                                        .width(if (isCurrent) 18.dp else 6.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (isCurrent) activeColor else Color.White.copy(alpha = 0.4f))
                                )
                            }
                        }
                    }
                }

                // --- DROPDOWN KACA ---
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    DropdownGlass(text = "Season: 2026", icon = Icons.Outlined.CalendarToday, onClick = {})
                    Spacer(modifier = Modifier.height(10.dp))
                    selectedEvent?.let {
                        DropdownGlass(
                            text = "${it.name.take(3).uppercase()} · ${it.circuit?.name ?: it.name}",
                            icon = Icons.Outlined.Flag,
                            onClick = {}
                        )
                    }
                }

                // --- TABS ---
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryTab("MotoGP", "motogp", selectedCategory, activeColor) { viewModel.setCategory("motogp") }
                    CategoryTab("Moto2", "moto2", selectedCategory, activeColor) { viewModel.setCategory("moto2") }
                    CategoryTab("Moto3", "moto3", selectedCategory, activeColor) { viewModel.setCategory("moto3") }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- GRID SESI ---
                val sessions = listOf("FP1", "PR", "FP2", "Q1", "Q2", "SPRINT", "RACE")
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(sessions) { sesi ->
                        SessionCard(
                            sesi = sesi,
                            event = selectedEvent,
                            activeColor = activeColor,
                            onClick = { if (selectedEvent != null) onEventClick(selectedEvent!!, 1) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeroCard(event: EventResponse, activeColor: Color) {
    val topImageUrl = event.assets?.find { it.type == "TOP" || it.type == "BACKGROUND" }?.path
    Box(modifier = Modifier.fillMaxSize()) {
        if (topImageUrl != null) {
            AsyncImage(
                model = topImageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(colors = listOf(Color.Transparent, DarkBg.copy(alpha = 0.8f), DarkBg))
            )
        )
        
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Garis miring (skewed)
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height(28.dp)
                        .graphicsLayer { rotationZ = -15f } // Efek miring
                        .background(activeColor)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = event.circuit?.name ?: event.name,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 28.sp,
                    maxLines = 2
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${event.name.uppercase()} · ${event.date_start?.take(10) ?: ""}",
                color = Color.LightGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DropdownGlass(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .glassmorphism(cornerRadius = 18, backgroundColor = Color(0xFF131317).copy(alpha = 0.6f))
            .bouncyClickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
fun RowScope.CategoryTab(title: String, id: String, selectedId: String, activeColor: Color, onClick: () -> Unit) {
    val isSelected = id == selectedId
    Box(
        modifier = Modifier
            .weight(1f)
            .height(46.dp)
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) activeColor else Color(0xFF131317).copy(alpha = 0.5f))
            .bouncyClickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun SessionCard(sesi: String, event: EventResponse?, activeColor: Color, onClick: () -> Unit) {
    val imageUrl = event?.assets?.find { it.type == "TOP" }?.path
    Box(
        modifier = Modifier
            .height(130.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF131317))
            .bouncyClickable { onClick() }
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl, contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.4f, // Biar gambarnya lebih berasa
                modifier = Modifier.fillMaxSize()
            )
        }
        // Gradient miring ala Claude
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.linearGradient(
                colors = listOf(activeColor.copy(alpha = 0.6f), Color.Transparent),
                start = androidx.compose.ui.geometry.Offset(0f, 1000f),
                end = androidx.compose.ui.geometry.Offset(500f, 0f)
            )
        ))

        Text(
            text = sesi,
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = 12.dp)
        )
        Text(
            text = "Hasil & info",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 11.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 16.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .size(36.dp)
                .clip(RoundedCornerShape(50))
                .background(activeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
fun BottomNavBar(activeColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(70.dp)
            .glassmorphism(cornerRadius = 35, backgroundColor = Color(0xFF131317).copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Outlined.Home, "Home", true, activeColor)
            BottomNavItem(Icons.Outlined.CalendarMonth, "Calendar", false, activeColor)
            BottomNavItem(Icons.Outlined.BarChart, "Standings", false, activeColor)
            BottomNavItem(Icons.Outlined.PlayCircleOutline, "Library", false, activeColor)
            BottomNavItem(Icons.Outlined.MoreHoriz, "More", false, activeColor)
        }
    }
}

@Composable
fun BottomNavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, isActive: Boolean, activeColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = if (isActive) activeColor else TextMuted, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, color = if (isActive) activeColor else TextMuted, fontSize = 11.sp, fontWeight = if(isActive) FontWeight.Bold else FontWeight.Normal)
    }
}
