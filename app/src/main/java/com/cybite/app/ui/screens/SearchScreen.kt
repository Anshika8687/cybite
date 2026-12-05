package com.cybite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cybite.app.data.Product
import com.cybite.app.data.SampleData
import com.cybite.app.ui.components.EmptyState
import com.cybite.app.ui.components.ProductImage
import com.cybite.app.ui.components.RoundIconButton
import com.cybite.app.ui.components.bounceClick
import com.cybite.app.ui.components.toRupees
import com.cybite.app.ui.theme.CybiteGrey
import com.cybite.app.ui.theme.CybiteRed
import com.cybite.app.ui.theme.CybiteStar
import com.cybite.app.viewmodel.CartViewModel
import com.cybite.app.viewmodel.SearchViewModel

@Composable
fun SearchScreen(
    searchVm: SearchViewModel,
    cartVm: CartViewModel,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    showMessage: (String) -> Unit
) {
    val query by searchVm.query.collectAsState()
    val recent by searchVm.recent.collectAsState()
    val results by searchVm.results.collectAsState()

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(Modifier.fillMaxSize()) {
        // ---------- search field ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                onClick = {
                    searchVm.onQueryChange("")
                    onBack()
                }
            )
            Spacer(Modifier.width(10.dp))
            TextField(
                value = query,
                onValueChange = { searchVm.onQueryChange(it) },
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
                    .shadow(3.dp, RoundedCornerShape(16.dp)),
                placeholder = { Text("Search products...", color = CybiteGrey) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = CybiteGrey) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { searchVm.onQueryChange("") }) {
                            Icon(Icons.Filled.Close, "Clear", tint = CybiteGrey)
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = CybiteRed
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    searchVm.commit(query)
                    focusManager.clearFocus()
                })
            )
        }

        // ---------- body ----------
        when {
            query.isBlank() -> SearchSuggestions(
                recent = recent,
                popular = searchVm.popular,
                onPick = { term ->
                    searchVm.onQueryChange(term)
                    searchVm.commit(term)
                    focusManager.clearFocus()
                },
                onRemove = { searchVm.removeRecent(it) },
                onClear = { searchVm.clearRecent() }
            )

            results.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Filled.SearchOff,
                    title = "No results found",
                    subtitle = "We couldn't find \"${query.trim()}\". Try a different keyword."
                )
            }

            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = navBottom + 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text("${results.size} results found", color = CybiteGrey, fontSize = 13.sp) }
                items(results, key = { it.id }) { p ->
                    SearchResultRow(
                        product = p,
                        onClick = {
                            searchVm.commit(query)
                            onProductClick(p.id)
                        },
                        onAdd = {
                            cartVm.addToCart(p)
                            showMessage("${p.name} added to cart")
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.SearchSuggestions(
    recent: List<String>,
    popular: List<String>,
    onPick: (String) -> Unit,
    onRemove: (String) -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        if (recent.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Searches", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Clear all",
                    color = CybiteRed,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.clickable(onClick = onClear).padding(4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            recent.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPick(item) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.History, null, tint = CybiteGrey, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(item, modifier = Modifier.weight(1f))
                    Icon(
                        Icons.Filled.Close,
                        "Remove",
                        tint = CybiteGrey,
                        modifier = Modifier.size(18.dp).clickable { onRemove(item) }
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        Text("Popular Searches", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            popular.forEach { term ->
                Text(
                    term,
                    color = CybiteRed,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .clickable { onPick(term) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchResultRow(product: Product, onClick: () -> Unit, onAdd: () -> Unit) {
    val categoryName = SampleData.categoryById(product.categoryId)?.name ?: ""
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick)
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductImage(product, Modifier.size(78.dp).clip(RoundedCornerShape(14.dp)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                product.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(categoryName, color = CybiteGrey, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, null, tint = CybiteStar, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(2.dp))
                Text("${product.rating}", fontSize = 12.sp)
            }
            Text(product.price.toRupees(), color = CybiteRed, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(CybiteRed)
                .clickable(onClick = onAdd),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, "Add to cart", tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}