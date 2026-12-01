package com.example.navigationlab.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.navigationlab.data.local.FavoriteStudentEntity

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteStudentEntity>,
    sortAscending: Boolean,
    onToggleSort: () -> Unit,
    onStudentClick: (Int) -> Unit,
    onBack: () -> Unit
) {
    ScreenScaffold(title = "Mahasiswa Favorit") { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onBack) { Text("Kembali") }
                TextButton(onClick = onToggleSort) {
                    Text(if (sortAscending) "Urutan: A-Z" else "Urutan: Z-A")
                }
            }
            if (favorites.isEmpty()) {
                Text("Belum ada mahasiswa favorit")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favorites, key = { it.id }) { student ->
                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onStudentClick(student.id)
                            }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "${student.firstName} ${student.lastName}".trim(),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(student.email, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
