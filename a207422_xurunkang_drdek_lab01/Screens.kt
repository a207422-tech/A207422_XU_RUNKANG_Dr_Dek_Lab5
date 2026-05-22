package com.example.a207422_xurunkang_drdek_lab01



import androidx.compose.animation.animateContentSize

import androidx.compose.foundation.BorderStroke

import androidx.compose.foundation.background

import androidx.compose.foundation.border

import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.*

import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.foundation.lazy.grid.GridCells

import androidx.compose.foundation.lazy.grid.LazyVerticalGrid

import androidx.compose.foundation.lazy.grid.items

import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.shape.CircleShape

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp






// Prepare (器具选择)

data class CoffeeMethod(val icon: String, val name: String, val detail: String)

val brewMethods = listOf(

    CoffeeMethod("⏳", "Chemex", "Clean & pure"), CoffeeMethod("⚗️", "AeroPress", "Smooth & fast"),

    CoffeeMethod("☕", "V60", "Classic pour-over"), CoffeeMethod("🧊", "Cold Brew", "Low acidity"),

    CoffeeMethod("🍯", "Bee House", "Wedge style"), CoffeeMethod("🌊", "Kalita", "Flat bottom"),

    CoffeeMethod("♨️", "Moka Pot", "Espresso style"), CoffeeMethod("🍵", "French Press", "Full body"),

    CoffeeMethod("🧪", "Siphon", "Vacuum brew")

)



@Composable

fun PrepareScreen(viewModel: SharedViewModel, onNext: () -> Unit) {

    var searchText by remember { mutableStateOf("") }

    val filteredList = brewMethods.filter { it.name.contains(searchText, ignoreCase = true) }



    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically

        ) {

            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.DarkGray), contentAlignment = Alignment.Center) { Text("👤", fontSize = 20.sp) }

            Text("≡ +", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Prepare Coffee", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)



        Text("Select a guide to start", fontSize = 16.sp, color = Color.DarkGray)

        Spacer(modifier = Modifier.height(16.dp))



        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {

            OutlinedTextField(

                value = searchText, onValueChange = { searchText = it }, placeholder = { Text("Search...") },

                singleLine = true, modifier = Modifier.weight(1f).height(54.dp),

                colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color.Gray, focusedBorderColor = MaterialTheme.colorScheme.primary)

            )

            Spacer(modifier = Modifier.width(12.dp))

            Button(onClick = { searchText = "" }, modifier = Modifier.height(54.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {

                Text("Clear", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)

            }

        }

        Spacer(modifier = Modifier.height(24.dp))



        LazyVerticalGrid(

            columns = GridCells.Fixed(3),

            horizontalArrangement = Arrangement.spacedBy(16.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {

            items(filteredList) { method ->

                var isExpanded by remember { mutableStateOf(false) }

                Card(

                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),

                    modifier = Modifier.fillMaxWidth().clickable { isExpanded = !isExpanded }.animateContentSize()

                ) {

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp).fillMaxWidth()) {

                        Box(modifier = Modifier.size(50.dp).clip(CircleShape).border(1.dp, Color.Gray, CircleShape), contentAlignment = Alignment.Center) { Text(method.icon, fontSize = 24.sp) }



                        Text(method.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 8.dp), maxLines = 1)

                        if (isExpanded) {



                            Text(method.detail, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(

                                onClick = {

                                    viewModel.selectBrewMethod(method.name)

                                    onNext()

                                },

                                modifier = Modifier.height(36.dp).fillMaxWidth(), contentPadding = PaddingValues(0.dp),

                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)

                            ) { Text("Select", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary) }

                        }

                    }

                }

            }

        }

    }

}



// 选择咖啡豆

data class CoffeeBean(val icon: String, val name: String, val notes: String)

val dummyBeans = listOf(

    CoffeeBean("🫘", "Ethiopian Yirgacheffe", "Floral, Lemon, Honey"),

    CoffeeBean("☕", "Colombian Supremo", "Chocolate, Caramel, Nutty")

)



@Composable

fun CoffeeScreen(viewModel: SharedViewModel, onNext: () -> Unit) {

    val appState by viewModel.uiState.collectAsState()



    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically

        ) {

            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.DarkGray), contentAlignment = Alignment.Center) { Text("👤", fontSize = 20.sp) }

            Text("+", fontSize = 32.sp, color = MaterialTheme.colorScheme.onBackground)

        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Coffee Beans", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)



        Text("Using method: ${appState.selectedBrewMethod}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))

        Spacer(modifier = Modifier.height(24.dp))



        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {

            items(dummyBeans) { bean ->

                Card(

                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),

                    modifier = Modifier.fillMaxWidth().clickable {

                        viewModel.selectBean(bean.name)





                        viewModel.saveToDatabase()



                        onNext()

                    }

                ) {

                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {

                        Text(bean.icon, fontSize = 40.sp)

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {



                            Text(bean.name, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)

                            Text(bean.notes, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)

                        }

                    }

                }

            }

        }

    }

}



// 屏幕 3

data class ShopItem(val icon: String, val name: String, val price: String)

val shopItems = listOf(ShopItem("🛍️", "Filtru Espresso Blend", "£15.00"), ShopItem("📦", "Guatemala Single Origin", "£18.50"))



@Composable

fun ShopScreen(viewModel: SharedViewModel) {

    val appState by viewModel.uiState.collectAsState()





    val savedCoffees by viewModel.coffeeDatabaseList.collectAsState()



    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically

        ) {

            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.DarkGray), contentAlignment = Alignment.Center) { Text("👤", fontSize = 20.sp) }

            Text("≡", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)

        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Shop & History", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)

        Spacer(modifier = Modifier.height(16.dp))



        LazyColumn(

            modifier = Modifier.fillMaxSize(),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {



            item {

                Card(

                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),

                    modifier = Modifier.fillMaxWidth(),

                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)

                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        Text("✨ Your Current Setup:", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Method: ${appState.selectedBrewMethod}", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)

                        Text("Bean: ${appState.selectedBean}", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)

                    }

                }

            }



            item {

                Spacer(modifier = Modifier.height(8.dp))

                Text("Saved History (Room DB)", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)

            }



            if (savedCoffees.isEmpty()) {

                item {

                    Text("No saved records in database yet.", color = Color.Gray, fontSize = 16.sp, fontWeight = FontWeight.Medium)

                }

            } else {

                items(savedCoffees) { entity ->

                    Card(

                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),

                        modifier = Modifier.fillMaxWidth()

                    ) {

                        Column(modifier = Modifier.padding(16.dp)) {

                            Text("Record ID: ${entity.id}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))

                            Spacer(modifier = Modifier.height(4.dp))

                            Text("Method: ${entity.brewMethod}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSecondaryContainer)

                            Text("Bean: ${entity.bean}", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSecondaryContainer)

                        }

                    }

                }

            }



            item {

                Spacer(modifier = Modifier.height(8.dp))

                Text("All Products", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)

            }



            items(shopItems) { item ->

                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), modifier = Modifier.fillMaxWidth()) {

                    Row(

                        modifier = Modifier.padding(16.dp).fillMaxWidth(),

                        horizontalArrangement = Arrangement.SpaceBetween,

                        verticalAlignment = Alignment.CenterVertically

                    ) {

                        Row(verticalAlignment = Alignment.CenterVertically) {

                            Text(item.icon, fontSize = 40.sp)

                            Spacer(modifier = Modifier.width(16.dp))

                            Text(item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                        }

                        Text(item.price, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.ExtraBold)

                    }

                }

            }

        }

    }

}