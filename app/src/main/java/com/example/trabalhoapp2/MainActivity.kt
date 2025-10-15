package com.example.trabalhoapp2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.text.input.KeyboardType

// Definição das cores para reutilização
val RicoDarkBlue = Color(0xFF0C1033)
val RicoOrange = Color(0xFFFF6600)
val RicoGrayText = Color(0xFF999999)
val RicoDarkBlueLight = Color(0xFF1F234B)
val RicoGreen = Color(0xFF4CAF50)
val RicoRed = Color(0xFFD32F2F)

data class Order(
    val id: Int,
    val ticker: String,
    val type: String,
    val quantity: Int,
    val price: Double,
    val status: String
)
data class PortfolioItem(
    val name: String,
    val percentage: Int,
    val value: String,
    val rentability: Double
)
data class ServiceItem(val name: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrabalhoAPP2()
        }
    }
}

@Preview
@Composable
fun TrabalhoAPP2() {
    val navController = rememberNavController()
    var nextOrderId by remember { mutableStateOf(1) }
    val orders = remember {
        mutableStateListOf(
            Order(0, "BBSE3F", "COMPRA", 100, 32.00, "Executada"),
            Order(-1, "ITSA4F", "VENDA", 50, 11.50, "Pendente")
        )
    }
    // Funções de CRUD para Ordens
    val addOrder: (String, String, Int, Double) -> Unit = { ticker, type, qty, price ->
        val newOrder = Order(nextOrderId, ticker, type, qty, price, "Pendente")
        orders.add(0, newOrder)
        nextOrderId++
    }
    val updateOrder: (Order) -> Unit = { updatedOrder ->
        val index = orders.indexOfFirst { it.id == updatedOrder.id }
        if (index != -1) {
            orders[index] = updatedOrder
        }
    }
    val deleteOrder: (Int) -> Unit = { id -> orders.removeAll { it.id == id } }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("bolsa") { BolsaScreen(navController) }
        composable("carteira") { CarteiraScreen(navController) }
        composable("config") { ConfigScreen(navController) }
        composable("banco") { BancoScreen(navController) }
        composable("orders_list") { OrdersScreen(navController, orders, deleteOrder) }
        composable("add_order") { AddEditOrderScreen(navController, addOrder = addOrder) }
        composable("edit_order/{orderId}") { backStackEntry ->
            val orderId = backStackEntry.arguments?.getString("orderId")?.toIntOrNull()
            val orderToEdit = orders.find { it.id == orderId }
            if (orderToEdit != null) {
                AddEditOrderScreen(navController, orderToEdit = orderToEdit, updateOrder = updateOrder)
            } else {
                Text("Ordem não encontrada", color = RicoRed)
            }
        }
    }
}
@Composable
fun LoginScreen(navController: NavController) {
    var cpf by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A043C)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Olá, faça seu login", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedTextField(
                value = cpf,
                onValueChange = { cpf = it },
                label = { Text("Digite seu CPF") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RicoOrange,
                    unfocusedBorderColor = RicoGrayText,
                    focusedLabelColor = RicoOrange,
                    unfocusedLabelColor = RicoGrayText
                )
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { navController.navigate("home") },
                colors = ButtonDefaults.buttonColors(containerColor = RicoOrange)
            ) {
                Text("Acessar")
            }
        }
    }
}
@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RicoDarkBlue)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text("Bem-vindo Rafael!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 32.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CardMenu(titulo = "Bolsa", modifier = Modifier.weight(1f)) { navController.navigate("bolsa") }
                CardMenu(titulo = "Carteiras", modifier = Modifier.weight(1f)) { navController.navigate("carteira") }
            }
            // Linha 2: Banco e Configurações
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CardMenu(titulo = "Banco", modifier = Modifier.weight(1f)) { navController.navigate("banco") }
                CardMenu(titulo = "Configurações", modifier = Modifier.weight(1f)) { navController.navigate("config") }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        LogoutButton(navController = navController)
    }
}
@Composable
fun CardMenu(titulo: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = RicoDarkBlueLight),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(titulo, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
@Composable
fun BolsaScreen(navController: NavController) {
    val acoes = listOf(
        "BBSE3F" to "R$ 32,46 ▲0,43%",
        "ITSA4F" to "R$ 11,36 ▲1,97%",
        "CMIG4F" to "R$ 11,36 ▲1,52%",
        "BBAS3F" to "R$ 21,81 ▼0,59%",
        "KLBN4F" to "R$ 3,68 ▲0,55%"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A043C))
            .padding(16.dp)
    ) {
        Text("Bolsa de Valores", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(acoes) { acao ->
                BolsaItem(nome = acao.first, valor = acao.second)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = { navController.navigate("home") }) {
            Text("Voltar")
        }
    }
}

@Composable
fun BolsaItem(nome: String, valor: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E50))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(nome, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(valor, color = if (valor.contains("▲")) RicoGreen else RicoRed, fontSize = 16.sp)
        }
    }
}
@Composable
fun BancoScreen(navController: NavController) {
    val servicos = listOf("Consulta de boletos - DDA", "Configurações Pix", "Seguros")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A043C))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Rafael", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Text("Saldo conta digital", color = Color.White, fontSize = 16.sp)
        Text("R$ 1.000.000,00", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = {  }, colors = ButtonDefaults.buttonColors(containerColor = RicoOrange)) {
                Text("Pix e Transferir")
            }
            Button(onClick = {  }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000))) {
                Text("Pagar")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E50)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Cartão Rico", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Saiba como adquirir o cartão ideal", color = RicoGrayText)
                Spacer(modifier = Modifier.height(10.dp))
                Button(onClick = {  }, colors = ButtonDefaults.buttonColors(containerColor = RicoOrange)) {
                    Text("Pedir cartão")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Serviços", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Column {
            servicos.forEach { servico ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E50))
                ) {
                    Text(servico, color = Color.White, modifier = Modifier.padding(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Voltar")
        }
    }
}
@Composable
fun ConfigScreen(navController: NavController) {
    val opcoes = listOf(
        "Aprovações",
        "Ordens",
        "Preferências de notificação",
        "Central de Segurança",
        "Perfil de investimentos",
        "Imposto de renda",
        "Avisos e Regras",
        "Indique e ganhe"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A043C))
            .padding(16.dp)
    ) {

        Text("Rafael", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Text("Mais informações", color = RicoGrayText, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(opcoes) { item ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clickable {  },
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E50))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item, color = Color.White, fontSize = 16.sp)
                        Text(">", color = RicoGrayText)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Voltar")
        }
    }
}
@Composable
fun CarteiraScreen(navController: NavController) {
    val portfolioItems = listOf(
        PortfolioItem("Fundos Imobiliários", 45, "R$ 450.000,00", 15.16),
        PortfolioItem("Ações", 50, "R$ 500.000,00", 15.24),
        PortfolioItem("Proventos", 5, "R$ 50.000,00", 0.0)
    )

    val serviceItems = listOf(
        ServiceItem("Ordens", Icons.Default.Receipt),
        ServiceItem("Aprovações", Icons.Default.CheckCircle),
        ServiceItem("Controle de garantia", Icons.Default.Bolt),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RicoDarkBlue)
            .verticalScroll(rememberScrollState())
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Total investido + Conta investimento",
                color = RicoGrayText,
                fontSize = 14.sp
            )
            Text(
                text = "Atualizado hoje às 17h36",
                color = RicoGrayText,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "R$ 1.000.000,00",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {  },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RicoOrange)
                ) {
                    Text("Investir")
                }
                Button(
                    onClick = {  },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RicoDarkBlueLight)
                ) {
                    Text("Resgatar")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }


        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = RicoDarkBlueLight),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Rentabilidade • Até 12/09/2025",
                    color = RicoGrayText,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "R$ 1.000.000,00",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = RicoGreen, fontWeight = FontWeight.Bold)) {
                                append("▲ 16,33 %")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• 42,47% do CDI",
                        color = RicoGrayText,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                SimpleLineChart(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))



        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Total investido • 3 Produtos",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            SimplePieChart(
                portfolioItems = portfolioItems,
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally)
            )


            Column(modifier = Modifier.heightIn(max = 250.dp)) {
                portfolioItems.forEach { item ->
                    PortfolioItem(item)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))


        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Serviços",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Mostrar mais ->",
                    color = RicoOrange,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable {  }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(modifier = Modifier.heightIn(max = 150.dp)) {
                serviceItems.forEach { item ->

                    if (item.name == "Ordens") {
                        ServiceListItem(item.name, item.icon, onClick = { navController.navigate("orders_list") })
                    } else {
                        ServiceListItem(item.name, item.icon)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("Voltar")
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun PortfolioItem(item: PortfolioItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { }
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(RicoGreen)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(text = item.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(text = "${item.percentage}%", color = RicoGrayText, fontSize = 12.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.value,
                    color = RicoGrayText,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "▲ ${item.rentability}%",
                    color = RicoGreen,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun ServiceListItem(text: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = RicoDarkBlueLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick) // Adicionado onClick
                .padding(vertical = 12.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = text,
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color.White
            )
        }
    }
}

@Composable
fun SimplePieChart(portfolioItems: List<PortfolioItem>, modifier: Modifier = Modifier) {
    val totalPercentage = portfolioItems.sumOf { it.percentage }.toFloat()
    val colors = listOf(RicoOrange, Color.White, RicoGreen)
    var startAngle = 0f

    Canvas(modifier = modifier) {
        portfolioItems.forEachIndexed { index, item ->
            val sweepAngle = (item.percentage.toFloat() / totalPercentage) * 360f
            drawArc(
                color = colors[index % colors.size],
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
fun SimpleLineChart(modifier: Modifier = Modifier) {
    val dataPoints = listOf(0.2f, 0.4f, 0.3f, 0.6f, 0.5f, 0.7f, 0.8f)

    Canvas(modifier = modifier) {
        val path = Path()
        val totalWidth = size.width
        val totalHeight = size.height
        val stepX = totalWidth / (dataPoints.size - 1)

        dataPoints.forEachIndexed { index, value ->
            val x = index * stepX
            val y = totalHeight - (totalHeight * value)
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = RicoGreen,
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )

        val dashedPath = Path()
        dashedPath.moveTo(0f, totalHeight * 0.5f)
        dashedPath.lineTo(totalWidth, totalHeight * 0.5f)

        drawPath(
            path = dashedPath,
            color = Color.White.copy(alpha = 0.5f),
            style = Stroke(
                width = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
        )
    }
}

@Composable
fun LogoutButton(navController: NavController) {
    Button(
        onClick = {
            navController.navigate("login") {
                popUpTo("login") { inclusive = true }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = RicoDarkBlueLight),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text("Sair", color = Color.White)
    }
}


val ValidTickers = listOf("BBSE3F", "ITSA4F", "CMIG4F", "BBAS3F", "KLBN4F")

@Composable
fun OrdersScreen(
    navController: NavController,
    orders: List<Order>,
    onDelete: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RicoDarkBlue)
            .padding(16.dp)
    ) {

        Text("Gestão de Ordens (CRUD)", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("C: + Ordem | R: Lista | U: Lápis | D: Lixeira", color = RicoGrayText, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(16.dp))


        LazyColumn(modifier = Modifier.weight(1f)) {
            items(orders, key = { it.id }) { order ->
                OrderItem(
                    order = order,
                    onEdit = {

                        navController.navigate("edit_order/${order.id}")
                    },
                    onDelete = onDelete
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Button(
            onClick = { navController.navigate("add_order") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RicoOrange)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Adicionar")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Nova Ordem (CREATE)")
        }


        Button(
            onClick = { navController.popBackStack() }, // Volta para a tela Carteira
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RicoDarkBlueLight)
        ) {
            Text("Voltar")
        }
    }
}

@Composable
fun OrderItem(
    order: Order,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    val isBuy = order.type == "COMPRA"
    val typeColor = if (isBuy) RicoGreen else RicoRed
    val statusColor = if (order.status == "Executada") RicoGrayText else RicoOrange

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = RicoDarkBlueLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {
                    Text(order.ticker, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(order.type, color = typeColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }


                Column(horizontalAlignment = Alignment.End) {
                    Text("R$ ${String.format("%.2f", order.price)}", color = Color.White, fontSize = 16.sp)
                    Text("${order.quantity} unidades", color = RicoGrayText, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Status: ${order.status}", color = statusColor, fontSize = 12.sp)

                Row {
                    // UPDATE: Botão de Edição
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar Ordem",
                        tint = RicoGrayText,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onEdit(order.id) }
                    )
                    Spacer(modifier = Modifier.width(16.dp))


                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Excluir Ordem",
                        tint = RicoRed,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onDelete(order.id) }
                    )
                }
            }
        }
    }
}
@Composable
fun AddEditOrderScreen(
    navController: NavController,
    orderToEdit: Order? = null,
    addOrder: ((String, String, Int, Double) -> Unit)? = null,
    updateOrder: ((Order) -> Unit)? = null
) {
    val isEditing = orderToEdit != null
    val title = if (isEditing) "Editar Ordem" else "Nova Ordem"

    // === ESTADOS DO INPUT (Unresolved reference estava acontecendo AQUI) ===
    var selectedTicker by remember { mutableStateOf(orderToEdit?.ticker ?: ValidTickers.first()) }
    var selectedType by remember { mutableStateOf(orderToEdit?.type ?: "COMPRA") }
    var quantityText by remember { mutableStateOf(orderToEdit?.quantity?.toString() ?: "") }
    var priceText by remember { mutableStateOf(orderToEdit?.price?.toString() ?: "") }


    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RicoDarkBlue)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))


        Text("Ação:", color = RicoGrayText, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(RicoDarkBlueLight)
                .clickable { expanded = true }
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(selectedTicker, color = Color.White)
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                ValidTickers.forEach { ticker ->
                    DropdownMenuItem(
                        text = { Text(ticker) },
                        onClick = {
                            selectedTicker = ticker
                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))


        Text("Tipo:", color = RicoGrayText, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            listOf("COMPRA", "VENDA").forEach { type ->
                Button(
                    onClick = { selectedType = type },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedType == type) RicoOrange else RicoDarkBlueLight
                    )
                ) {
                    Text(type)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))


        OutlinedTextField(
            value = quantityText,
            onValueChange = { quantityText = it.filter { char -> char.isDigit() } },
            label = { Text("Quantidade") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))


        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it.filter { char -> char.isDigit() || char == '.' } },
            label = { Text("Preço Unitário (R$)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val qty = quantityText.toIntOrNull()
                val price = priceText.toDoubleOrNull()
                if (qty != null && price != null && qty > 0 && price > 0) {
                    if (isEditing && orderToEdit != null && updateOrder != null) {

                        val newStatus = if (orderToEdit.status == "Pendente") "Pendente" else "Executada"
                        updateOrder(orderToEdit.copy(
                            ticker = selectedTicker,
                            type = selectedType,
                            quantity = qty,
                            price = price,
                            status = newStatus
                        ))
                    } else if (addOrder != null) {

                        addOrder(selectedTicker, selectedType, qty, price)
                    }
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = RicoOrange)
        ) {
            Text(if (isEditing) "Salvar Alterações (UPDATE)" else "Enviar Ordem (CREATE)")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = RicoDarkBlueLight)

        ) {
            Text("Cancelar")
        }
    }
}