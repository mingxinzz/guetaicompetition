package com.example.miaicb

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserInfo(navController : NavController ) {
    // Implement your user information UI here
   Scaffold (
       topBar = {
           CenterAlignedTopAppBar(
               colors = TopAppBarDefaults.topAppBarColors(
                   containerColor = Color.White // 设置 TopAppBar 背景为白色
               ),
               title = {
                   Text(
                       text = "账户",
                       fontWeight = FontWeight.Bold,
                       fontSize = 20.sp
                   )
                       },
               navigationIcon = {
                   IconButton(onClick = {
                       navController.popBackStack()
                   }) {
                       Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Menu")
                   }
               }
           )

       },
       containerColor = Color.White,
   ){
       Column {
           Text(text = "用户信息", fontSize = 20.sp)
           Row {

           }
       }

   }
}

@Preview
@Composable
fun UserInfoPreview() {
//    UserInfo()
}