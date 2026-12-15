package com.yixinsunn.mydancelife.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.yixinsunn.mydancelife.ui.video.VideoLibraryRoute
import com.yixinsunn.mydancelife.ui.notes.FreeNotesRoute
import com.yixinsunn.mydancelife.ui.plans.PlanRoute
import androidx.compose.ui.unit.dp

@Composable
fun MyDanceLifeApp(
    videoLibraryContent: (@Composable () -> Unit)? = null,
    freeNotesContent: (@Composable () -> Unit)? = null,
    practicePlanContent: (@Composable () -> Unit)? = null
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedNotesSubTab by rememberSaveable { mutableIntStateOf(0) }
    var pendingPlanId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("库") },
                    label = { Text("视频库") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("记") },
                    label = { Text("笔记") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> if (videoLibraryContent != null) {
                    videoLibraryContent()
                } else {
                    VideoLibraryRoute()
                }
                else -> NotesScreen(
                    selectedSubTab = selectedNotesSubTab,
                    onSubTabSelected = { selectedNotesSubTab = it },
                    freeNotesContent = {
                        if (freeNotesContent != null) {
                            freeNotesContent()
                        } else {
                            FreeNotesRoute(
                                onPlanClick = { planId ->
                                    pendingPlanId = planId
                                    selectedNotesSubTab = 1
                                }
                            )
                        }
                    },
                    practicePlanContent = {
                        if (practicePlanContent != null) {
                            practicePlanContent()
                        } else {
                            PlanRoute(
                                focusedPlanId = pendingPlanId,
                                onFocusConsumed = { pendingPlanId = null }
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun NotesScreen(
    selectedSubTab: Int,
    onSubTabSelected: (Int) -> Unit,
    freeNotesContent: @Composable () -> Unit,
    practicePlanContent: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedSubTab) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { onSubTabSelected(0) },
                text = { Text("笔记") }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { onSubTabSelected(1) },
                text = { Text("练习计划") }
            )
        }
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (selectedSubTab == 0) {
                freeNotesContent()
            } else {
                practicePlanContent()
            }
        }
    }
}
