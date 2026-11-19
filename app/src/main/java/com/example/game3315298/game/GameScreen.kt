package com.example.game3315298.game
import androidx.compose.ui.graphics.Path
import androidx.compose.runtime.Composable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign


@Composable
fun GameScreen() {
    var gameStarted by remember { mutableStateOf(false) }
    var playerX by remember { mutableStateOf(0f) }
    var playerY by remember { mutableStateOf(0f) }
    //Estado del juego
    var playerInitialized by remember { mutableStateOf(false) }
    var screenWidth by remember { mutableStateOf(0f) }
    var screenHeight by remember { mutableStateOf(0f) }
    //Estado de la puntuación
    var score by remember { mutableStateOf(0) }
    //Estado de la vida
    var lives by remember { mutableStateOf(3) }
    var gameOver by remember { mutableStateOf(false) }
    // val enemies = createEnemyFormation()
    var enemies by remember { mutableStateOf(createEnemyFormation()) }
    var enemyDirection by remember { mutableStateOf(1f) }
    var enemySpeed by remember { mutableStateOf(5f) }
    var enemyDropDistance by remember { mutableStateOf(20f) }
    //Estado de los disparos
    var fireRequested by remember { mutableStateOf(false) }
    var bullets by remember { mutableStateOf(listOf<Bullet>()) }
    // Movimineto y eliminación de proyectiles
    LaunchedEffect(Unit) {
        while(true){
            delay(16L)
            if(gameStarted){
                bullets = bullets.map{ bullet->
                    bullet.copy(y = bullet.y-8f)
                }
                    .filter { bullet -> bullet.y > 0f }
            }
        }
    }
    //Movimiento horizontal de los enemigos
    /*LaunchedEffect(Unit) {
        while (true) {
            delay(30L)
            if(gameStarted && screenWidth>0f && enemies.isNotEmpty()){
                val enemyWidth = 60f
                val margin = enemyWidth/2
                val speed = 20f
                val dropDistance = 20f
                val leftEdge = enemies.minOf { it.x - margin }
                val rightEdge = enemies.maxOf { it.x + margin }
                val reachedEdge = (enemyDirection > 0f && rightEdge + speed >= screenWidth) ||
                        (enemyDirection < 0f && leftEdge - speed <= 0f)

                if( reachedEdge ){
                    enemyDirection*=-1f
                    enemies = enemies.map { enemy ->
                        enemy.copy(y = enemy.y + dropDistance)
                    }
                }
                enemies = enemies.map { enemy ->
                    enemy.copy(x=enemy.x + speed * enemyDirection)
                }
            }
        }
    }*/
    //Movimiento vertical de los enemigos
    LaunchedEffect(Unit) {
        while (true) {
            delay(30L)
            if(gameStarted && screenWidth>0f && enemies.isNotEmpty()){
                val enemyWidth = 60f
                val margin = enemyWidth/2
                val speed = 3f
                val dropDistance = 20f
                val hightEdge = enemies.minOf { it.y - margin }
                val floorEdge = enemies.maxOf { it.x + margin }
                val reachedEdge = (enemyDirection > 0f && floorEdge + speed >= screenWidth) ||
                        (enemyDirection < 0f && hightEdge - speed <= 0f)

                if(reachedEdge){
                    enemyDirection*=1f
                    enemies = enemies.map {enemy ->
                        enemy.copy(x=enemy.y + dropDistance)
                    }
                }
                enemies = enemies.map { enemy ->
                    enemy.copy(y=enemy.y + speed * enemyDirection)
                }
            }
        }
    }
    // Colisión de enemigos y disparos
    LaunchedEffect(gameStarted) {
        while (gameStarted) {
            val hitBullets = mutableSetOf<Bullet>()
            val hitEnemies = mutableSetOf<Enemy>()
            //Detectar colisiones entre enemigos y disparos
            bullets.forEach { bullet ->
                enemies.forEach { enemy ->
                    val collisionX = kotlin.math.abs(bullet.x - enemy.x) < 34f
                    val collisionY = kotlin.math.abs(bullet.y - enemy.y) < 20f
                    if (collisionX && collisionY) {
                        hitBullets.add(bullet)
                        hitEnemies.add(enemy)
                    }
                }
            }
            // Eliminar enemigos y disparopa colisionados
            if (hitBullets.isNotEmpty()){
                bullets = bullets.filterNot { it in hitBullets }
                enemies = enemies.filterNot { it in hitEnemies }
                // Incrementar la puntuación
                score += hitEnemies.size*100
            }
            // Detectar la colisión entre nave y enemigos
            val hitShip = enemies.filter { enemy ->
                val collisionX = kotlin.math.abs(enemy.x - playerX) < 70f
                val collisionY = kotlin.math.abs(enemy.y - playerY) < 50f
                collisionX && collisionY
            }
            // Descontar vidas y eliminar enemigos colisionados
            if (hitShip.isNotEmpty()){
                enemies = enemies.filterNot { it in hitShip }
                lives = (lives - hitShip.size).coerceAtLeast(0)
                if (lives == 0) {
                    gameStarted = false
                    gameOver = true
                }
            }

            // Detectar enemigos fuera del limite inferior de la pantalla
            val enemiesAtBottom = enemies.filter { enemy ->
                enemy.y + 100f >= screenHeight
            }
            if(enemiesAtBottom.isNotEmpty()){
                enemies = enemies.filterNot { it in enemiesAtBottom }
            }
            lives = (lives - enemiesAtBottom.size).coerceAtLeast(0)
            if(lives==0){
                gameStarted = false
                gameOver = true
            }
            kotlinx.coroutines.delay(16L)
        }
    }

    fun generateEnemy(): Enemy{
        val enemyWidth = 60f
        val randomX = kotlin.random.Random.nextFloat() *
                (screenWidth - enemyWidth) + enemyWidth/2f
        return Enemy(x= randomX,y= 40f)
    }
    LaunchedEffect(gameStarted) {
        while (gameStarted){
            delay(30L)
            if(enemies.size<=8 && screenWidth > 0f){
                enemies = enemies + generateEnemy()
            }
        }
    }


    Column(modifier = Modifier.fillMaxSize()
        .background(Color.Black)
        .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        //HUD superior : puntuación y vidas
        Row(modifier =Modifier.fillMaxWidth()
            .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically){
            Column{
                Text(
                    text = "SCORE",
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
                Text(
                    text = "%04d".format(score),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "LIVES",
                    color = Color.LightGray,
                    fontSize = 12.sp,

                    )
                Text(
                    text = "☠️".repeat(lives),
                    color = Color.Red,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        //El título solo aparce antes de iniciar
        if(!gameStarted){
            Text(
                text = "SPACE SHOOTER",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        // Game over
        if(gameOver){
            Text(
            text = "GAME OVER",
            color = Color.Red,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
                textAlign = TextAlign.Center
            )
        }

        // Restaurar valores
        fun resetGame(){
            score = 0
            lives = 3
            bullets = emptyList()
            enemies = listOf(
                Enemy(x = screenWidth * 0.25f,
                    y = screenHeight * 0.18f),
                Enemy(x = screenWidth * 0.50f,
                    y = screenHeight * 0.18f),
                Enemy(x = screenWidth * 0.75f,
                    y = screenHeight * 0.18f)

            )
            enemyDirection = 1f
            playerX = screenWidth / 2f
            playerY = screenHeight - 80f
            gameOver = false
            gameStarted = true
        }
        //Escenario exclusivo del juego
        Box(modifier = Modifier.fillMaxWidth()
            .weight(1f)){

            Canvas(modifier = Modifier.fillMaxSize()
                .onSizeChanged { size->
                    screenWidth = size.width.toFloat()
                    screenHeight = size.height.toFloat()
                    if (!playerInitialized) {
                        playerX = size.width / 2f
                        playerY = size.height - 80f
                        enemies = listOf(
                            Enemy(size.width*0.25f,size.height*0.18f),
                            Enemy(size.width*0.50f,size.height*0.18f),
                            Enemy(size.width*0.75f,size.height*0.18f))
                        playerInitialized = true
                    }
                }
                .pointerInput(Unit){detectDragGestures(
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if(gameStarted){
                            val shipWidth = 80f
                            playerX =( playerX + dragAmount.x)
                                .coerceIn(shipWidth/2
                                    , screenWidth - shipWidth/2)
                            playerY = (playerY + dragAmount.y)
                                .coerceIn(shipWidth/2
                                    , screenHeight - shipWidth/2)
                        }
                    }
                )}) {
                drawRect(color = Color.Black)
                //Nave del jugador
                val shipWidth = 80f
                val shipHeight = 80f
                val left = playerX - shipWidth / 2
                val top = playerY - shipHeight / 2
                val right = playerX + shipWidth / 2
                val bottom = playerY + shipHeight / 2
                val shipPath = Path().apply {
                    moveTo(playerX, top)
                    lineTo(left, bottom)
                    lineTo(playerX, bottom - 15f)
                    lineTo(right, bottom)
                    close()
                }
                drawPath(shipPath, color = Color.White)
                //Dibujar enemigos
                enemies.forEach { enemy ->
                    val enemyWidth = 60f
                    val enemyHeight = 40f
                    drawRect(
                        color = Color.Red,
                        topLeft = Offset(
                            enemy.x - enemyWidth / 2,
                            enemy.y - enemyHeight / 2),

                        size = Size(enemyWidth, enemyHeight)
                    )

                }
                //Dibujar disparos
                bullets.forEach { bullet->
                    drawRect(
                        color = Color.Yellow,
                        topLeft = Offset(
                            bullet.x - 4f,
                            bullet.y - 15f),
                        size = Size(8f, 20f))
                }
            }
        }
        //Controles fuera del escenario
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp,
                alignment = Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically)
        {

            if(gameOver){
                Button(onClick = {
                    resetGame()
                }, modifier = Modifier.weight(1f)){
                    Text(text = "RESTART")
                }
            }else if(!gameStarted) {
                Button(onClick = {
                    gameStarted = true
                },modifier = Modifier.weight(1f)) {
                    Text(text = "START")
                }
            }else{
                Button(onClick = {
                    bullets = bullets + Bullet(
                        x= playerX,
                        y= playerY-40f)
                },modifier = Modifier.weight(1f)){
                    Text(text = "FIRE")
                }
            }
        }
    }
}

fun createEnemyFormation(): List<Enemy>{
    return listOf(
        Enemy(150f,150f),
        Enemy(300f,150f),
        Enemy(450f,150f)
    )
}