package com.estehangettt.motogp.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
    val listState = rememberLazyListState()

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
            // PAKAI LAZY COLUMN BIAR SEMUA BISA DI SCROLL
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize().padding(bottom = paddingValues.calculateBottomPadding())
            ) {
                // 1. TOP BAR
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Image(
                                painter = painterResource(id = R.drawable.ic_motogp_logo),
                                contentDescription = "Logo",
                                modifier = Modifier.height(28.dp),
                                colorFilter = ColorFilter.tint(Color.White)
                            )
                            Row(modifier = Modifier.padding(top = 4.dp)) {
                                Text("Replay Hub ", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                                Text("Pro", color = activeColor, fontSize = 16.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
                            }
                        }
                        IconButton(
                            onClick = { }, 
                            modifier = Modifier.size(44.dp).background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(50))
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = Color.White)
                        }
                    }
                }

                // 2. HERO BANNER (Tinggi 330dp persis CSS)
                if (events.isNotEmpty()) {
                    item {
                        Box(modifier = Modifier.height(330.dp).fillMaxWidth()) {
                            HorizontalPager(state = pagerState) { page ->
                                HeroCard(event = events[page], activeColor = activeColor)
                            }
                            
                            // Indikator Dots (Cuma 3, persis Claude)
                            val current = pagerState.currentPage
                            val start = maxOf(0, minOf(current - 1, events.size - 3))
                            val dots = events.slice(start until minOf(start + 3, events.size))

                            Row(
                                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                dots.forEachIndexed { index, event ->
                                    val isCurrent = events[current] == event
                                    Box(
                                        modifier = Modifier
                                            .width(16.dp)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(if (isCurrent) activeColor else Color.White.copy(alpha = 0.45f))
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. DROPDOWN KACA
                item {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                        DropdownGlass(text = "Season: 2026", icon = Icons.Outlined.CalendarToday, onClick = {})
                        Spacer(modifier = Modifier.height(12.dp))
                        selectedEvent?.let {
                            DropdownGlass(
                                text = "${it.name.take(3).uppercase()} · ${it.circuit?.name ?: it.name}",
                                icon = Icons.Outlined.Flag,
                                onClick = {}
                            )
                        }
                    }
                }

                // 4. TABS (MotoGP, Moto2, Moto3)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryTab("MotoGP", "motogp", selectedCategory, activeColor) { viewModel.setCategory("motogp") }
                        CategoryTab("Moto2", "moto2", selectedCategory, activeColor) { viewModel.setCategory("moto2") }
                        CategoryTab("Moto3", "moto3", selectedCategory, activeColor) { viewModel.setCategory("moto3") }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 5. GRID SESI (Dibikin per baris biar masuk ke LazyColumn)
                val sessions = listOf("FP1", "PR", "FP2", "Q1", "Q2", "SPRINT", "RACE")
                items(sessions.chunked(2)) { rowSessions ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowSessions.forEach { sesi ->
                            Box(modifier = Modifier.weight(1f)) {
                                SessionCard(
                                    sesi = sesi,
                                    event = selectedEvent,
                                    activeColor = activeColor,
                                    onClick = { if (selectedEvent != null) onEventClick(selectedEvent!!, 1) }
                                )
                            }
                        }
                        // Kalau ganjil, kasih spacer biar sejajar
                        if (rowSessions.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                
                // Spacer bawah biar gak ketutup Bottom Nav
                item { Spacer(modifier = Modifier.height(100.dp)) }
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
        // Gradient Overlay CSS: linear-gradient(to bottom, rgba(9,9,11,.6), transparent 35%, rgba(9,9,11,.55) 65%, var(--bg))
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkBg.copy(alpha = 0.6f),
                        Color.Transparent,
                        DarkBg.copy(alpha = 0.55f),
                        DarkBg
                    ),
                    startY = 0f,
                    endY = 1000f
                )
            )
        )
        
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(7.dp)
                        .height(26.dp)
                        .graphicsLayer { rotationZ = -18f }
                        .background(activeColor)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = event.circuit?.name ?: event.name,
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 28.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${event.name.uppercase()} · ${event.date_start?.take(10) ?: ""}",
                color = Color(0xFFD1D5DB),
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal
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
            // Background mirip CSS: rgba(255,255,255,0.03)
            .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
            .bouncyClickable { onClick() }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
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
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .then(
                if (isSelected) Modifier.shadow(12.dp, RoundedCornerShape(50), ambientColor = activeColor, spotColor = activeColor)
                else Modifier.border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(50))
            )
            .background(if (isSelected) activeColor else Color.White.copy(alpha = 0.05f))
            .bouncyClickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun SessionCard(sesi: String, event: EventResponse?, activeColor: Color, onClick: () -> Unit) {
    val imageUrl = event?.assets?.find { it.type == "TOP" }?.path
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF131317))
            .border(1.dp, activeColor.copy(alpha = 0.28f), RoundedCornerShape(22.dp))
            .bouncyClickable { onClick() }
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl, contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.28f,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Gradient linear CSS: linear-gradient(35deg, color-mix(...), transparent 65%)
        Box(modifier = Modifier.fillMaxSize().background(
            Brush.linearGradient(
                colors = listOf(activeColor.copy(alpha = 0.38f), Color.Transparent),
                start = Offset(0f, 1000f),
                end = Offset(1000f, 0f)
            )
        ))

        Text(
            text = sesi,
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.align(Alignment.TopStart).padding(start = 18.dp, top = 18.dp)
        )
        Text(
            text = "Hasil & info",
            color = Color(0xFFD1D5DB),
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 18.dp, bottom = 18.dp)
        )
        // Tombol panah
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .size(36.dp)
                .clip(RoundedCornerShape(50))
                .background(if (imageUrl != null) Color.Black.copy(alpha = 0.55f) else activeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun BottomNavBar(activeColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .height(70.dp)
            .background(Color(0xFF141418).copy(alpha = 0.7f), RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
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
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = label, tint = if (isActive) activeColor else TextMuted, modifier = Modifier.size(24.dp))
        Text(label, color = if (isActive) activeColor else TextMuted, fontSize = 11.sp, fontWeight = if(isActive) FontWeight.Bold else FontWeight.Normal)
    }
}
