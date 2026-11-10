package com.nesyou.popli.ui.profile.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.nesyou.popli.resources.Res
import com.nesyou.popli.resources.account
import com.nesyou.popli.resources.personal_information
import com.nesyou.popli.ui.core.components.SkeletonBlock

@Composable
internal fun EditProfileSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 8.dp, bottom = 15.dp),
        ) {
            SkeletonBlock(modifier = Modifier.size(120.dp), shape = CircleShape)
            SkeletonBlock(
                modifier = Modifier.align(Alignment.BottomEnd).size(40.dp),
                shape = CircleShape,
            )
        }
        listOf(
            Res.string.personal_information to 3,
            Res.string.account to 2,
        ).forEach { (title, rowCount) ->
            EditProfileSection(title = title) {
                repeat(rowCount) { index ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        SkeletonBlock(
                            modifier = Modifier.size(44.dp),
                            shape = MaterialTheme.shapes.small,
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.5f).height(14.dp))
                            SkeletonBlock(modifier = Modifier.fillMaxWidth(0.75f).height(14.dp))
                        }
                        SkeletonBlock(modifier = Modifier.size(20.dp))
                    }
                    if (index < rowCount - 1) {
                        HorizontalDivider(modifier = Modifier.padding(start = 74.dp, end = 16.dp))
                    }
                }
            }
        }
    }
}
