package com.example.a207422_xurunkang_drdek_lab01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.a207422_xurunkang_drdek_lab01.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        val database = CoffeeDatabase.getDatabase(applicationContext)
        val repository = CoffeeRepository(database.coffeeDao())

        setContent {
            AppTheme {
                val navController = rememberNavController() // tk1初始化导航控制器


                // 这样 ViewModel 才有能力将数据持久化并写入 Room 本地数据库文件
                val viewModel: SharedViewModel = viewModel(
                    factory = SharedViewModelFactory(repository)
                )

                MainAppScreen(navController, viewModel) //tk3将控制器和 ViewModel 注入主应用
            }
        }
    }
}


@Composable
fun MainAppScreen(navController: NavHostController, viewModel: SharedViewModel) { // 接收导航和ViewModel参数
    val navBackStackEntry by navController.currentBackStackEntryAsState() // 监听当前导航栈状态 (看你在哪个页面)
    val currentRoute = navBackStackEntry?.destination?.route // 获取当前屏幕的路由名称 (名字)

    Scaffold(
        bottomBar = { BottomNavBar(navController, currentRoute) }, // 将路由信息传给底部导航栏，用来高亮图标
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
// NavHost 是一个容器，负责装载不同的页面
        NavHost( // 定义导航宿主容器 NavHost
            navController = navController, // 绑定刚才创建的导航控制器
            startDestination = "prepare", // 设定!!起始!!屏幕 可能考
            modifier = Modifier.padding(paddingValues) // 让出底部导航栏的位置
        ) {
// 路由设定：当 navController 叫 "prepare" 时，就显示 PrepareScreen
            composable("prepare") {
                PrepareScreen(viewModel, onNext = { navController.navigate("coffee") }) // 传入 ViewModel 和跳转指令
            }
            composable("coffee") {
                CoffeeScreen(viewModel, onNext = { navController.navigate("shop") }) // 传入 ViewModel 和跳转指令
            }
            composable("shop") {
                ShopScreen(viewModel) // 最后一页展示总结
            }
        }
    }
}



@Composable
fun BottomNavBar(navController: NavHostController, currentRoute: String?) { // 接收 navController 供点击使用
    Row(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavBarItem("☕", "Prepare", currentRoute == "prepare") { navController.navigate("prepare") } // 点击时调用 navigate 跳转到 prepare
        NavBarItem("🫘", "Coffee", currentRoute == "coffee") { navController.navigate("coffee") }
        NavBarItem("🛍️", "Shop", currentRoute == "shop") { navController.navigate("shop") }
    }
}

@Composable
fun NavBarItem(icon: String, label: String, isSelected: Boolean, onClick: () -> Unit) {
// 如果是当前选中的页面，颜色变深；否则变灰
    val color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Text(icon, fontSize = 24.sp)
        Text(label, fontSize = 10.sp, color = color, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}