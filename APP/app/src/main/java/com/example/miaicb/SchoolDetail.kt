package com.example.miaicb

import android.annotation.SuppressLint
import android.net.Uri
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun SchoolDetail(navController: NavController) {
    val context = LocalContext.current
    var videoUri by remember { mutableStateOf<Uri?>(null) }

    // 请求存储权限
    val permissionState = rememberPermissionState(permission = Manifest.permission.READ_MEDIA_VIDEO)

    // 视频选择器
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                if (permissionState.status.isGranted) {
                    videoUri = it
                } else {
                    permissionState.launchPermissionRequest()
                }
            }
        }
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                ),
                title = {
                    Text(
                        text = "学校简介",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "返回")
                    }
                }
            )
        },
        containerColor = Color.White,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // 视频播放区域
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.Black.copy(alpha = 0.1F))
                    .clickable { videoPicker.launch("video/*") },
                contentAlignment = Alignment.Center
            ) {
                if (videoUri != null) {
                    VideoPlayer(videoUri = videoUri!!)
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .background(Color.Black.copy(alpha = 0.1F)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "选择视频",
                            tint = Color.White,
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
            }

            // 学校简介内容
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "桂林电子科技大学简介",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0),
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                IntroSection("历史沿革：从工业摇篮到信息时代", """
                   桂电的历史可以追溯到 1960 年，那是一个激情燃烧的岁月，国家工业建设如火如
荼。学校最初隶属于第四机械工业部，后来又经历了电子工业部、机械电子工业部等
多次管理体制的转变。2000 年，学校管理体制转为中央与地方共建、以地方管理为
主。2006 年，经教育部批准，正式更名为桂林电子科技大学。
在桂电的发展历程中，得到了党和国家领导人的高度重视。1990 年，时任中共中央总
书记江泽民同志亲临学校视察，并题词“为发展电子工业培养更多的合格人才”，这不
仅是对桂电的肯定，更是对学校未来发展的殷切期望。""")

                IntroSection("学科专业：电子信息领域的璀璨明珠", """
                   桂电的学科专业设置紧密围绕电子信息领域，形成了以工为主，工、管、文、理、
经、法、艺多学科协调发展的格局。学校现有本科专业 73 个，其中国家级一流专业建
设点 23 个，通过工程教育认证专业 19 个。电子信息工程、通信工程、计算机科学与
技术等专业，不仅是桂电的王牌专业，也在国内同类专业中具有很高的知名度和影响
力。
桂电的电子信息类专业课程设置非常务实，注重与行业的接轨。比如，电子信息工程
专业的学生在校期间就能接触到华为、中兴等知名企业的实际项目，为毕业后迅速适
应职场打下坚实的基础。学校的实验室配备了先进的仪器设备，为学生提供了良好的
实践平台。在这里，你可以亲手搭建机器人、编写程序、设计电路，真正实现理论与
实践的完美结合。  """)

                IntroSection("师资力量：学术与实践的双重保障", """
                 桂电拥有一支实力雄厚的师资队伍，其中不乏国家级教学名师、享受国务院特殊津贴
专家等。老师们不仅在学术上造诣深厚，还非常注重学生的成长和发展。他们采用启
发式、讨论式等多种教学方法，激发学生的学习兴趣和创新思维。
在桂电，你还能感受到浓厚的学术氛围。学校经常邀请国内外知名学者来校讲学，举
办各类学术讲座和研讨会。这些活动不仅拓宽了学生的视野，也为师生之间的学术交
流提供了良好的平台。
                """)

                IntroSection("科研实力：创新驱动，服务社会", """
               桂电在科研方面也取得了显著的成绩。学校入选了“卓越工程师教育培养计划”、“新
工科研究与实践项目”等多项国家级科研项目。近年来，桂电承担了大量国家级、省
部级科研项目，科研成果丰硕。
学校的科研工作紧密围绕国家和地方的经济社会发展需求，特别是在电子信息、智能
制造等领域，为地方经济发展做出了重要贡献。桂电还与众多企业建立了长期稳定的
合作关系，通过产学研合作，将科研成果转化为实际生产力。
就业升学：广阔的前
                """)
                IntroSection("就业升学：广阔的前景，无限的可能", """
               桂电的毕业生就业率常年保持在 90%以上，尤其是在电子信息类专业，很多学生毕业
后顺利进入华为、中兴、阿里巴巴等一线知名企业。学校还与众多企业建立了实习基
地，为学生提供了丰富的实习机会。
除了就业，桂电的升学率也很高。每年都有不少同学考上国内外知名高校的研究生，
继续深造。学校还积极鼓励学生参加各类学科竞赛和创新创业活动，培养学生的实践
能力和创新精神，为未来的发展打下坚实的基础。
                """)

                IntroSection("校园环境：山水之间的知识殿堂", """
               桂电的校园环境可以用“美如画”来形容。学校位于世界著名的山水旅游名城——桂
林市，这里山清水秀，景色宜人。桂电的主校区花江校区，更是将自然美景与现代建
筑完美融合。漫步在校园中，你可以欣赏到四季变换的美景，呼吸到清新的空气，仿
佛置身于一个天然的大氧吧。
学校的硬件设施也相当完善，图书馆、体育馆、实验室等一应俱全。图书馆藏书丰
富，为学生提供了良好的学习资源。体育馆设施先进，满足了学生多样化的体育锻炼
需求。
                """)

                IntroSection("校园生活：丰富多彩，充满活力", """
               在桂电，你不仅可以学到专业知识，还能享受到丰富多彩的校园生活。学校有各类学
生社团 100 多个，涵盖了学术科技、文化艺术、体育健身等多个领域。无论你对什么
感兴趣，都能找到属于自己的社团。
校园文化活动也是丰富多彩，科技文化节、校园歌手大赛、运动会等各类活动贯穿全
年。这些活动不仅丰富了学生的课余生活，也为大家提供了展示自我的舞台。
                """)

                IntroSection("未来展望：砥砺前行，再创辉煌", """
               如今，桂电正朝着建设成为国内一流、国际知名的高水平大学的目标迈进。学校将继
续秉承“以人为本、奉献社会”的理念，努力培养更多适应社会需求的高素质人才。
未来，桂电将进一步加强学科建设，提升科研水平，拓展国际合作与交流，为学生的
成长和发展提供更广阔的平台。我们相信，在全体师生的共同努力下，桂电的明天一
定会更加美好！
这就是我们的学校——桂林电子科技大学，一个充满梦想与希望的地方。如果你对电
子信息领域感兴趣，欢迎加入桂电，一起开启美好的大学生活！
                """)


                // 最后一段
                Text(
                    text = "  这就是我们的学校——桂林电子科技大学，一个充满梦想与希望的地方！",
                    fontSize = 18.sp,
                    color = Color(0xFF1565C0),
                    modifier = Modifier.padding(top = 24.dp))
            }
        }
    }
}

@Composable
fun IntroSection(title: String, content: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = content,
            fontSize = 16.sp,
            color = Color.Gray,
            lineHeight = 22.sp)
    }
}

// 视频播放组件
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(videoUri: Uri?) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context)
            .build()
            .apply {
                repeatMode = ExoPlayer.REPEAT_MODE_OFF
                videoScalingMode = C.VIDEO_SCALING_MODE_SCALE_TO_FIT
            }
    }

    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    if (videoUri != null) {
        val mediaItem = MediaItem.fromUri(videoUri)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        // 使用方式改为：
        PlayerView(context).apply {
            player = exoPlayer
            useController = true
            setShowNextButton(false)
            setShowPreviousButton(false)
        }
        // 自定义加载指示器
        if (exoPlayer.playbackState != Player.STATE_READY) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color.White
            )
        }
    }
}
