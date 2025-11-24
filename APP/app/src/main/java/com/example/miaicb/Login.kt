package com.example.miaicb

import android.annotation.SuppressLint
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.miaicb.ui.theme.MIAICBTheme

class Login(private val context: Context) {

    // 定义用于用户名和密码的键
    private val USERNAME_KEY = stringPreferencesKey("username")
    private val PASSWORD_KEY = stringPreferencesKey("password")
    private val REMEMBER_USER_KEY = stringPreferencesKey("remember_user")

    @OptIn(ExperimentalMaterial3Api::class)
    @SuppressLint("NotConstructor")
    @Composable
    fun Login(
        navController: NavController,
//        onRegisterClick: () -> Unit,
        onLoginSuccess : () -> Unit
    ) {
        var name by remember { mutableStateOf("") }
        var pwd by remember { mutableStateOf("") }
        var rememberUser by remember { mutableStateOf(false) }

        val coroutineScope = rememberCoroutineScope()
//
//        LaunchedEffect(Unit) {
//            val userPreferences = context.dataStore.data.first()
//            name = userPreferences[USERNAME_KEY] ?: ""
//            pwd = userPreferences[PASSWORD_KEY] ?: ""
//            rememberUser = userPreferences[REMEMBER_USER_KEY]?.toBoolean() ?: false
//        }

        val pwdVisualTransformation = PasswordVisualTransformation()
        var showPwd by remember { mutableStateOf(true) }
        val transformation = if (showPwd) pwdVisualTransformation else VisualTransformation.None

        Box {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .align(Alignment.TopStart),
                horizontalAlignment = Alignment.CenterHorizontally,
//                verticalArrangement = Arrangement.Start
            ) {
                Spacer(modifier = Modifier.height(185.dp))
                Image(
                    painter = painterResource(id = R.drawable.logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = "嗨！我是桂电迎新小助手",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Spacer(modifier = Modifier.size(8.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxHeight(0.5f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color.White)
                    .padding(40.dp)
                    .align(Alignment.BottomCenter)
            ) {
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    placeholder = { Text(stringResource(R.string.username_placeholder)) },
                    onValueChange = { name = it },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.AccountBox, contentDescription = stringResource(R.string.username_description))
                    },
                    colors = TextFieldDefaults.textFieldColors(containerColor = Color.White),
                )
                Spacer(modifier = Modifier.height(15.dp))
                TextField(
                    value = pwd,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.password_placeholder)) },
                    onValueChange = { pwd = it },
                    visualTransformation = transformation,
                    colors = TextFieldDefaults.textFieldColors(containerColor = Color.White),
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = stringResource(R.string.password_description))
                    },
                    trailingIcon = {
                        IconButton(onClick = { showPwd = !showPwd }) {
                            Icon(
                                painter = painterResource(id = if (showPwd) R.drawable.eye_show else R.drawable.eye_hide),
                                contentDescription = null,
                                Modifier.size(24.dp)
                            )
                        }
                    },
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = rememberUser,
                        onCheckedChange = { rememberUser = it }
                    )
                    Text(text = stringResource(R.string.remember_password), color = Color.Gray)

                    Spacer(modifier = Modifier.weight(1f))

                    TextButton(onClick = {
                        navController.navigate("register")
//                        onRegisterClick()
                    }) {
                        Text(
                            text = stringResource(R.string.register),
                            color = Color(0xFFFF4081),
                            fontSize = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val gradientBrush = Brush.horizontalGradient(colors = listOf(Color(0xFF81D4FA), Color(0xFF0288D1)))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(gradientBrush)
                ) {
                    Button(
                        onClick = {

                            navController.navigate("main")
                            Toast.makeText(context, "登录成功", Toast.LENGTH_SHORT).show()
//                            if (rememberUser) {
//                                coroutineScope.launch {
//                                    context.dataStore.edit { preferences ->
//                                        preferences[USERNAME_KEY] = name
//                                        preferences[PASSWORD_KEY] = pwd
//                                        preferences[REMEMBER_USER_KEY] = "true"
//                                    }
//                                }
//                            } else {
//                                coroutineScope.launch {
//                                    context.dataStore.edit { preferences ->
//                                        preferences[USERNAME_KEY] = ""
//                                        preferences[PASSWORD_KEY] = ""
//                                        preferences[REMEMBER_USER_KEY] = "false"
//                                    }
//                                }
//                            }

                        },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(8.dp),
                        colors = ButtonDefaults.buttonColors(Color.Transparent)
                    ) {
                        Text(stringResource(R.string.login), color = Color.White, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    MIAICBTheme {
        val context = LocalContext.current
        Login(context).Login(navController = rememberNavController(), onLoginSuccess = {})
    }


}