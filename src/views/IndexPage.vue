<template>
  <div class="main-container">
    <!-- 侧边栏 -->
    <el-aside width="280px" class="sidebar">
      <div class="sidebar-header">
        <img src="../logo/Group 3.png" alt="" />
        <el-button type="primary" @click="newChat" class="new-chat-btn">
          新对话
        </el-button>
      </div>
      <!-- 资讯组件 -->
      <div class="news-box" @click="toNews">
        <img src="@/assets/资讯.svg" alt="" class="news-icon">
        <span class="news-text">桂电资讯</span>
        <img src="@/assets/向右箭头.svg" alt="" class="news-right">
      </div>
      <!-- 历史记录 -->
      <el-scrollbar class="history-scroll">
        <el-menu class="history-list">
          <el-menu-item v-for="(session, index) in chatHistory" :key="index" @click="(event) => loadChat(event, index)">
            <span class="history-title">{{ session.title }}</span>
            <el-button :icon="Delete" circle class="delete-btn" @click.stop="deleteChat(index)" />
          </el-menu-item>
        </el-menu>
      </el-scrollbar>

    </el-aside>
    <div class="register-area" v-if="!isLogin">
      <el-button type="primary" @click="showAuthDialog = true" class="register-btn">
        登录/注册
      </el-button>
    </div>
    <div class="user-center" v-if="isLogin">
      <el-image style="width: 50px; height: 50px" :src="headPic" :fit="cover"></el-image>
      <span>{{ name }}</span>
      <el-button type="primary" @click="logout">退出登录</el-button>
    </div>
    <!-- 主聊天区域 -->
    <div class="chat-container" v-show="!newsFlag">
      <!-- 聊天内容 -->
      <el-scrollbar class="chat-scroll" ref="scrollbar">
        <div class="chat-messages">
          <div v-for="(message, index) in messages.slice(1)" :key="index" class="message-container"
            :class="{ 'user-message': message.sender === 'user' }">
            <el-avatar :class="message.sender" :style="message.sender === 'user' ? userStyle : botStyle">
              {{ message.sender === "user" ? "我" : "AI" }}
            </el-avatar>
            <div class="message-bubble" :class="message.sender === 'user' ? 'user-bubble' : 'bot-bubble'">
              <pre>{{ message.text }}</pre>
              <el-image v-if="message.imageData" class="message-image " :src="message.imageData" :zoom-rate="1.2"
                :max-scale="7" :min-scale="0.2" :preview-src-list="[message.imageData]" show-progress :initial-index="4"
                fit="cover" />
            </div>
          </div>
        </div>
      </el-scrollbar>

      <!-- 介绍部分 -->
      <div class="chat-informent" v-show="messages.length === 1">
        <div class="chat-logoarea">
          <div class="chat-logo">
            <img src="../logo/Group 3.png" style="vertical-align: middle" />
          </div>
          <span>我是漓言桂语，很高兴能和你一起聊天！</span>
        </div>
        <div class="chat-text">
          我可以帮你写代码、读文件、写作各种创意内容，请把你的任务交给我吧~
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area" :class="{ 'has-messages': messages.length > 1 }">
        <div class="input-area2">
          <el-input v-model="userInput" placeholder="给漓言桂语问一个问题吧~" @keyup.enter="sendMessage" class="input-box"
            clearable :autosize="{ minRows: 2, maxRows: 6 }">
            <!-- 上传图片功能 -->
            <template #prefix>
              <el-upload :http-request="upload" :on-success="handleSuccess" :on-error="handleError" :limit="1"
                :show-file-list="false">
                <el-button type="primary" class="pic-identify">
                  上传图片
                </el-button>
              </el-upload>
            </template>
            <!-- 发送按钮 -->
            <template #append>
              <el-button type="primary" @click="sendMessage" :loading="sending" class="send-btn" title="发送">
              </el-button>
            </template>
          </el-input>
        </div>
        <div class="voice-input">
          <el-tooltip effect="dark" :content="isListening ? '停止录音' : '语音输入'" placement="top">
            <el-button circle @click="toggleVoiceInput" :type="isListening ? 'danger' : 'primary'" class="voice-btn"
              style="width: 30px;height: 30px;">
              <el-icon v-if="!isListening">
                <Mic />
              </el-icon>
              <el-icon v-else>
                <VideoPause />
              </el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </div>
    </div>
    <div class="news-container" v-show="newsFlag">
      <div class="GUET-introduce">
        <h1>桂电简介</h1>
        <p>
          嘿，朋友！让我来给你好好讲讲我的学校——桂林电子科技大学，简称“桂电”。这可是个充满活力和机遇的地方，下面我就带你一起走进桂电的世界。
        </p>
        <h3>历史沿革：从工业摇篮到信息时代</h3>
        <p>
          桂电的历史可以追溯到1960年，那是一个激情燃烧的岁月，国家工业建设如火如荼。学校最初隶属于第四机械工业部，后来又经历了电子工业部、机械电子工业部等
          多次管理体制的转变。2000年，学校管理体制转为中央与地方共建、以地方管理为主。2006年，经教育部批准，正式更名为桂林电子科技大学。
        </p>
        <p>
          在桂电的发展历程中，得到了党和国家领导人的高度重视。1990年，时任中共中央总书记江泽民同志亲临学校视察，并题词“为发展电子工业培养更多的合格人才”，这不仅是对桂电的肯定，更是对学校未来发展的殷切期望。
        </p>
        <h3>学科专业：电子信息领域的璀璨明珠</h3>
        <p>
          桂电的学科专业设置紧密围绕电子信息领域，形成了以工为主，工、管、文、理、经、法、艺多学科协调发展的格局。学校现有本科专业73个，其中国家级一流专业建设点23个，通过工程教育认证专业19个。电子信息工程、通信工程、计算机科学与技术等专业，不仅是桂电的王牌专业，也在国内同类专业中具有很高的知名度和影响
          力。
        </p>
        <p>
          桂电的电子信息类专业课程设置非常务实，注重与行业的接轨。比如，电子信息工程专业的学生在校期间就能接触到华为、中兴等知名企业的实际项目，为毕业后迅速适应职场打下坚实的基础。学校的实验室配备了先进的仪器设备，为学生提供了良好的实践平台。在这里，你可以亲手搭建机器人、编写程序、设计电路，真正实现理论与实践的完美结合。
        </p>
        <h3>师资力量：学术与实践的双重保障</h3>
        <p>
          桂电拥有一支实力雄厚的师资队伍，其中不乏国家级教学名师、享受国务院特殊津贴专家等。老师们不仅在学术上造诣深厚，还非常注重学生的成长和发展。他们采用启发式、讨论式等多种教学方法，激发学生的学习兴趣和创新思维。
        </p>
        <p>
          在桂电，你还能感受到浓厚的学术氛围。学校经常邀请国内外知名学者来校讲学，举办各类学术讲座和研讨会。这些活动不仅拓宽了学生的视野，也为师生之间的学术交流提供了良好的平台。
        </p>
        <h3>科研实力：创新驱动，服务社会</h3>
        <p>
          桂电在科研方面也取得了显著的成绩。学校入选了“卓越工程师教育培养计划”、“新工科研究与实践项目”等多项国家级科研项目。近年来，桂电承担了大量国家级、省部级科研项目，科研成果丰硕。
        </p>
        <p>
          学校的科研工作紧密围绕国家和地方的经济社会发展需求，特别是在电子信息、智能制造等领域，为地方经济发展做出了重要贡献。桂电还与众多企业建立了长期稳定的合作关系，通过产学研合作，将科研成果转化为实际生产力。
        </p>
        <h3>就业升学：广阔的前景，无限的可能</h3>
        <p>
          桂电的毕业生就业率常年保持在90%以上，尤其是在电子信息类专业，很多学生毕业后顺利进入华为、中兴、阿里巴巴等一线知名企业。学校还与众多企业建立了实习基地，为学生提供了丰富的实习机会。
        </p>
        <p>
          除了就业，桂电的升学率也很高。每年都有不少同学考上国内外知名高校的研究生，继续深造。学校还积极鼓励学生参加各类学科竞赛和创新创业活动，培养学生的实践能力和创新精神，为未来的发展打下坚实的基础。
        </p>
        <h3>校园环境：山水之间的知识殿堂</h3>
        <p>
          桂电的校园环境可以用“美如画”来形容。学校位于世界著名的山水旅游名城——桂林市，这里山清水秀，景色宜人。桂电的主校区花江校区，更是将自然美景与现代建筑完美融合。漫步在校园中，你可以欣赏到四季变换的美景，呼吸到清新的空气，仿佛置身于一个天然的大氧吧。
        </p>
        <p>
          学校的硬件设施也相当完善，图书馆、体育馆、实验室等一应俱全。图书馆藏书丰富，为学生提供了良好的学习资源。体育馆设施先进，满足了学生多样化的体育锻炼需求。
        </p>
        <h3>校园生活：丰富多彩，充满活力</h3>
        <p>
          在桂电，你不仅可以学到专业知识，还能享受到丰富多彩的校园生活。学校有各类学生社团100多个，涵盖了学术科技、文化艺术、体育健身等多个领域。无论你对什么感兴趣，都能找到属于自己的社团。
        </p>
        <p>
          校园文化活动也是丰富多彩，科技文化节、校园歌手大赛、运动会等各类活动贯穿全年。这些活动不仅丰富了学生的课余生活，也为大家提供了展示自我的舞台。
        </p>
        <h3>未来展望：砥砺前行，再创辉煌</h3>
        <p>
          如今，桂电正朝着建设成为国内一流、国际知名的高水平大学的目标迈进。学校将继续秉承“以人为本、奉献社会”的理念，努力培养更多适应社会需求的高素质人才。
        </p>
        <p>
          未来，桂电将进一步加强学科建设，提升科研水平，拓展国际合作与交流，为学生的成长和发展提供更广阔的平台。我们相信，在全体师生的共同努力下，桂电的明天一定会更加美好！
        </p>
        <p>
          这就是我们的学校——桂林电子科技大学，一个充满梦想与希望的地方。如果你对电子信息领域感兴趣，欢迎加入桂电，一起开启美好的大学生活！
        </p>
      </div>
      <div class="video-box"><video src="@/assets/guet.mp4" class="video" controls></video></div>
    </div>
    <!-- 登录对话框 -->
    <el-dialog v-model="showAuthDialog" width="450px" class="auth-dialog" :close-on-click-modal="false">
      <img src="../logo/Group 5.png" style="width: 418px;">
      <el-tabs v-model="activeTab" stretch @tab-change="handleTabChange">
        <!-- 登录标签页 -->
        <el-tab-pane label="登录" name="login">
          <el-form ref="loginFormRef" :model="loginForm" label-width="50px">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入账号/用户名/邮箱" prefix-icon="User" clearable
                style="height: 44px; padding-right: 30px; " />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password
                prefix-icon="Lock" clearable style="height: 44px; padding-right: 30px;" />
            </el-form-item>
            <div class="form-actions">
              <el-button type="primary" @click="handleLogin" round :loading="loginLoading">
                立即登录
              </el-button>
            </div>
          </el-form>
        </el-tab-pane>

        <!-- 注册标签页 -->
        <el-tab-pane label="注册" name="register">
          <el-form ref="registerFormRef" :model="registerForm" label-width="50px">
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入账号/用户名/邮箱" prefix-icon="User" clearable
                style="height: 44px; padding-right: 30px;" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password
                prefix-icon="Lock" clearable style="height: 44px; padding-right: 30px;" />
            </el-form-item>
            <el-form-item prop="confirmPassword">

            </el-form-item>
            <div class="form-actions">
              <el-button type="success" @click="handleRegister" round :loading="registerLoading">
                立即注册
              </el-button>
            </div>
          </el-form>
        </el-tab-pane>
      </el-tabs>

      <div class="dialog-footer">
        <span class="tip-text">{{ activeTab === 'login' ? '没有账号？' : '已有账号？' }}</span>
        <el-button link type="primary" @click="toggleTab">
          {{ activeTab === 'login' ? '立即注册' : '立即登录' }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted, provide } from "vue";
import { ElMessage } from "element-plus";
import axios from "axios";
import request from '@/utils/request';
import lib from '@/assets/图书馆.jpg';
import yayuan from '@/assets/雅园餐厅.jpg';
import Fqu from '@/assets/F区溶苑.jpg';
import sixian from '@/assets/思贤湖.jpg';
import erjiao from '@/assets/二教.jpg';
import yijiao from '@/assets/一教.jpg';
import sanjiao from '@/assets/三教.jpg';
import shiyi from '@/assets/十一教.jpg';
import shiqi from '@/assets/十七教.jpg';
import headPic from '@/assets/头像.svg'
import { Mic, Delete } from '@element-plus/icons-vue';
import { VideoPause } from '@element-plus/icons-vue';
const userInput = ref("");
const messages = reactive([{ flag: false }]);
const chatHistory = reactive([]);
const sending = ref(false);
const scrollbar = ref(null);
let newsFlag = ref(false);
// 语音识别相关
const isListening = ref(false);
const recognition = ref(null);
const finalTranscript = ref('');
const previousText = ref('');
// 认证对话框相关
const showAuthDialog = ref(false);
const activeTab = ref("login");
const loginLoading = ref(false);
const registerLoading = ref(false);
//记录用户名
const name = ref('');
//判断是否已登录
const isLogin = ref(false);

//百度 AI 接口的 access_token
const baiduToken =
  "24.83e92c897cb21ed8c7caf95b8e6aa170.2592000.1745319850.282335-118144160";

const upload = (options) => {
  const file = options.file;

  const reader = new FileReader();
  reader.readAsDataURL(file);
  reader.onload = async () => {
    const base64Image = reader.result;
    const urlEncodedImage = encodeURIComponent(reader.result.split(",")[1]); // 去除前缀 "data:image/jpeg;base64,"

    try {
      //添加图片到聊天页面
      messages.push({
        sender: "user",
        imageData: base64Image,
        timestamp: new Date().getTime(),
      });
      scrollToBottom();
      // 调用百度植物识别接口
      const response = await axios.post(
        `https://aip.baidubce.com/rest/2.0/image-classify/v1/plant?access_token=${baiduToken}`,
        `image=${urlEncodedImage}&baike_num=1`,
        {
          headers: {
            "Content-Type": "application/x-www-form-urlencoded",
          },
        }
      );
      // 成功时调用 onSuccess
      options.onSuccess(response.data);
    } catch (error) {
      // 失败时调用 onError
      options.onError(error);
    }
  };
};

// 上传成功回调
const handleSuccess = (response) => {
  ElMessage.success("上传并识别成功");
  userInput.value = "";
  scrollToBottom();
  // console.log('response', response)
  const data =
    "图像中的植物最有可能是" + response.result[0].baike_info.description;
  messages.push({
    text: data,
    sender: "bot",
    timestamp: new Date().getTime(),
  });
  scrollToBottom();
};

// 上传失败回调
const handleError = (error) => {
  ElMessage.error("上传或识别失败");
  console.error(error);
};


const userStyle = {
  backgroundColor: "#409EFF",
  color: "#fff",
};

const botStyle = {
  backgroundColor: "#67C23A",
  color: "#fff",
};

const toNews = () => {
  newsFlag.value = !newsFlag.value;
  if (messages.length > 1) {
    const title = messages[1].text.substring(0, 12) || "新对话";
    chatHistory.push({
      title,
      messages: [...messages],
    });

    messages.splice(1, messages.length);
  }
};

const sendMessage = async () => {
  const text = userInput.value.trim();
  if (!text) return;

  messages.push({
    text,
    sender: "user",
    timestamp: new Date().getTime(),
  });
  userInput.value = "";
  messages.push({
    text: '思考中……',
    sender: "bot",
    timestamp: new Date().getTime(),
  });
  scrollToBottom();

  try {
    sending.value = true;
    const response = await request.post('/ai/chat',
      {
        category: 1,
        word: text
      });
    //移除“思考中……”的提示
    messages.pop();
    console.log(response.data)
    const data = response.data

    if (text.includes('图书馆')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: lib,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('思援湖')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: siyuan,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('思贤湖')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: sixian,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('F区') || text.includes('溶苑')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: Fqu,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('雅园')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: yayuan,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('二教')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: erjiao,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('一教')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: yijiao,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('三教')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: sanjiao,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('十一教')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: shiyi,
        timestamp: new Date().getTime(),
      });
    }
    else if (text.includes('十七教')) {
      messages.push({
        text: data,
        sender: "bot",
        imageData: shiqi,
        timestamp: new Date().getTime(),
      });
    }
    else {
      messages.push({
        text: data,
        sender: "bot",
        timestamp: new Date().getTime(),
      });
    }
    scrollToBottom();
  } catch (error) {
    ElMessage.error("消息发送失败: " + error.message);
  } finally {
    scrollToBottom();
    sending.value = false;
  }
};

const scrollToBottom = () => {
  nextTick(() => {
    console.log("scrollbar", scrollbar.value);
    if (scrollbar.value) {
      scrollbar.value.setScrollTop(scrollbar.value.wrapRef.scrollHeight);
    }
  });
};

const newChat = () => {

  newsFlag.value = false;

  if (messages.length > 1) {
    let title = "新对话";
    if (messages[1].text) {
      title = messages[1].text.substring(0, 12);
    } else if (messages[1].imageData) {
      title = "图片对话";
    }
    chatHistory.push({
      title,
      messages: [...messages],
    });
    // messagesFlagToFalse();
    // console.log(messages);
    messages.splice(1, messages.length);
    getChatHistory();
    // messagesFlagToTrue();
  }
};

const loadChat = async (event, index) => {
  newsFlag.value = false
  // messages.splice(1, messages.length, ...chatHistory[index].messages);
  console.log(chatHistory[index].id)
  messages.splice(1, messages.length);
  const topicId = chatHistory[index].id;
  try {
    const response = await request.get(`/ai/${topicId}`)
    const mesList = response.data;
    console.log(mesList);
    mesList.forEach(item => {
      if (item.category === '1') {
        messages.push({
          text: item.word,
          sender: "user",
          timestamp: item.createTime,
        })
      } else if (item.category === '0') {
        messages.push({
          text: item.word,
          sender: "bot",
          timestamp: item.createTime,
        })
      }

    });

    scrollToBottom();
  } catch (error) {
    ElMessage.error("请求失败");
  }


};

const deleteChat = async (index) => {
  // chatHistory.splice(index, 1);
  // ElMessage.success("删除成功");
  console.log('deleID', chatHistory[index].id)
  const response = await request.delete(
    '/ai', {
    params: { topicId: chatHistory[index].id }
  });
  getChatHistory();
};
//
// 表单数据
const loginForm = reactive({
  username: "",
  password: ""
});

const registerForm = reactive({
  username: "",
  password: "",
  confirmPassword: ""
});

// 验证规则
const formRules = reactive({
  username: [
    { required: true, message: "请输入用户名", trigger: "blur" },
    { min: 3, max: 12, message: "长度在3-12个字符", trigger: "blur" }
  ],
  password: [
    { required: true, message: "请输入密码", trigger: "blur" },
    { min: 6, max: 18, message: "长度在6-18个字符", trigger: "blur" }
  ],
  confirmPassword: [
    { required: true, message: "请确认密码", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error("两次输入密码不一致"));
        } else {
          callback();
        }
      },
      trigger: "blur"
    }
  ]
});

// 切换选项卡
const toggleTab = () => {
  activeTab.value = activeTab.value === "login" ? "register" : "login";
};

// 处理选项卡变化
const handleTabChange = () => {
  loginForm.username = "";
  loginForm.password = "";
  registerForm.username = "";
  registerForm.password = "";
  registerForm.confirmPassword = "";
};

// 处理登录
const handleLogin = async () => {
  console.log('开始登录')
  try {
    const username = loginForm.username;
    const password = loginForm.password;
    registerLoading.value = true;
    console.log('开始发送请求')
    const response = await request.post(
      '/user/login',
      {
        username,
        password
      });
    console.log(response.data.token)
    localStorage.setItem('token', response.data.token)
    isLogin.value = true;
    localStorage.setItem('name', username);
    name.value = username;
    showAuthDialog.value = false;
    getChatHistory();
  } catch (error) {
    ElMessage.error("登录失败");
  }
};
// 退出登录
const logout = () => {
  localStorage.clear();
  window.location.reload();
}
// 处理注册
const handleRegister = async () => {
  console.log('kaishizhuce')
  try {
    const username = registerForm.username;
    const password = registerForm.password;
    console.log(typeof (username))
    registerLoading.value = true;
    console.log('开始发送请求')
    const response = await request.post(
      '/user/register',
      {
        username,
        password
      });
    console.log(response)
  } catch (error) {
    ElMessage.error("注册失败");
  }
};

//语音

const initSpeechRecognition = () => {
  if ('webkitSpeechRecognition' in window) {
    recognition.value = new webkitSpeechRecognition();
    // 提升识别速度和响应性
    recognition.value.continuous = true; // 保持持续监听
    recognition.value.interimResults = true;
    recognition.value.lang = 'zh-CN';
    recognition.value.maxAlternatives = 3;

    // 优化音频处理参数
    recognition.value.audioContextOptions = {
      echoCancellation: true,
      noiseSuppression: true,
      autoGainControl: true
    };
    recognition.value.onstart = () => {
      isListening.value = true;
      previousText.value = userInput.value;
    };

    recognition.value.onresult = (event) => {
      let interimTranscript = '';
      for (let i = event.resultIndex; i < event.results.length; ++i) {
        if (event.results[i].isFinal) {
          finalTranscript.value += event.results[i][0].transcript;
        } else {
          interimTranscript += event.results[i][0].transcript;
        }
      }
      // 基于保存的内容追加新结果
      userInput.value = previousText.value + finalTranscript.value + interimTranscript;
    };

    recognition.value.onerror = (event) => {
      ElMessage.error('语音识别错误: ' + event.error);
    };

    recognition.value.onend = () => {
      isListening.value = false;
      previousText.value = userInput.value;
      finalTranscript.value = '';
      // 自动滚动到底部
      scrollToBottom();
    };
  } else {
    ElMessage.warning('当前浏览器不支持语音识别功能，请使用最新版Chrome浏览器');
  }
};

const toggleVoiceInput = () => {
  if (!recognition.value) {
    initSpeechRecognition();
  }

  if (isListening.value) {
    recognition.value.stop();
  } else {
    recognition.value.start();
  }
};
//获取对话历史
const getChatHistory = async () => {
  if (localStorage.getItem('token')) {
    isLogin.value = true;
    name.value = localStorage.getItem('name');
    const response = await request.get(
      '/ai/page', {
      params: {
        page: 1,
        pageSize: 100
      }
    })
    console.log(response.data.records)
    const historyData = response.data.records;
    chatHistory.length = 0;
    historyData.forEach((item, index) => {
      item.updateWord = item.updateWord.slice(0, 10);
      chatHistory.push({
        id: item.id,
        title: item.updateWord
      });
    });
    console.log('chatHistory', chatHistory)
  }
}

onMounted(() => {
  // 初始化时检查浏览器支持
  if (!('webkitSpeechRecognition' in window)) {
    ElMessage.warning('当前浏览器不支持语音识别功能');
  }
  getChatHistory();

});
</script>

<style lang="scss" scoped>
.main-container {
  display: flex;
  background: #ffffff;

  .sidebar {
    position: relative;
    background: rgb(228 228 228);
    border-radius: 25px;
    color: white;
    border-right: 1px solid #e4e7ed;

    .sidebar-header {
      padding: 25px 10px 34px 20px;

      img {
        width: 50%;
        height: 100%;
        object-fit: contain;
        position: relative;
        left: 60px;
        padding-bottom: 20px;
      }

      .new-chat-btn {
        width: 100%;
        border: none;
        border-radius: 10px;
        font-size: large;
      }
    }

    .news-box {
      // background-color: #fff;
      // width: auto;
      height: 60px;
      padding: 0 10px;
      border-radius: 4px;
      display: flex;
      // justify-content: center;
      align-items: center;
      cursor: pointer;

      .news-icon {
        display: block;
        height: 20px;
        margin-right: 15px;
      }

      .news-text {
        flex: 1;
        line-height: 50px;
        // display: block;
        color: black;
        // text-align: center;
      }

      .news-right {
        display: block;
        height: 20px;
        margin-left: 10px;
      }
    }

    .news-box:hover {
      background-color: rgb(168, 168, 168);
    }


    .history-scroll {
      height: calc(84vh - 180px);

      .history-list {
        background: transparent;
        border: none;

        :deep(.el-menu-item) {
          height: 60px;
          display: flex;
          align-items: center;
          justify-content: space-between;
          background: white;
          margin: 5px 10px;
          border-radius: 4px;

          .history-title {
            flex: 1;
            overflow: hidden;
            text-overflow: ellipsis;
          }

          .delete-btn {
            padding: 5px;
            font-size: 12px;

            .el-icon {
              margin-right: 0;
            }
          }
        }
      }
    }
  }

  .chat-container {
    flex: 1;
    display: flex;
    flex-direction: column;
    position: relative;

    .chat-scroll {
      flex: 1;
      padding: 20px;
      padding-bottom: 160px;

      .chat-messages {
        max-width: 1200px;
        margin: 0 auto;

        .message-container {
          display: flex;
          margin: 15px 0;
          align-items: flex-start;

          &.user-message {
            flex-direction: row-reverse;

            .message-bubble {
              margin-right: 15px;
              margin-left: 0;
            }
          }

          &.bot-message {
            .message-bubble {
              margin-left: 15px;
              margin-right: 0;

            }
          }

          .el-avatar {
            flex-shrink: 0;
            margin: 0 15px;
          }

          .message-bubble {
            max-width: 70%;
            padding: 12px 16px;
            border-radius: 6px;
            line-height: 1.6;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);

            pre {
              margin: 0;
              white-space: pre-wrap;
              font-family: inherit;
            }

            .message-image {
              max-width: 100%;
              height: 500px;
              border-radius: 5px;
            }
          }

          .bot-bubble {
            background: #ffffff;
            color: #303133;
            font-size: 18px;
            border-radius: 0 12px 12px 12px;
          }

          .user-bubble {
            background: #409eff;
            color: white;
            font-size: 18px;
            border-radius: 12px 0 12px 12px;
          }
        }
      }
    }

    .input-area {
      background: #ececec;
      box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.05);
      display: flex;
      justify-content: center;
      border-radius: 25px;
      width: 860px;
      padding: 20px 0;
      position: absolute;
      left: 50%;
      transform: translateX(-50%);
      transition: all 0.4s ease;
      flex-direction: column;

      &:not(.has-messages) {
        top: 50%;
        transform: translate(-50%, -50%);
      }

      &.has-messages {
        bottom: -50px;
        top: auto;
      }

      .input-area2 {
        width: 837px;
        min-height: 50px;
        padding: 10px;
        background: #ececec;
        border-radius: 24px;
        display: flex;
        align-items: center;

        .input-box {
          width: 824px;
          height: 56px;
          font-size: inherit;
          line-height: inherit;
          font-family: inherit;

          :deep(.el-input__prefix) {
            background: #ececec;
            box-shadow: none;
            transition: background 0.3s ease;
            position: absolute;
            top: 100%;
            /* 移到输入框下方 */
            left: 20px;
            /* 距离左侧 20px */
            // bottom: -40px;
            /* 调整与输入框底部的距离 */
            // margin: 65px 0 0 20px;

            .pic-identify {
              height: 36px;
              width: 83px;
              color: #409eff;
              background-color: transparent;
            }
          }

          :deep(.el-input-group__append) {
            background: #ececec;
            box-shadow: none;
            transition: background 0.3s ease;

            .send-btn {
              padding: 0 25px;
              background-image: url("@/assets/发送.svg");
              background-size: cover;
              width: 50px;
              height: 50px;

              &:hover {
                transform: scale(1.2);
                transition: transform 0.3s ease;
              }
            }
          }

          :deep(.el-input__wrapper) {
            background-color: #ececec;
            border-radius: 8px;
            box-shadow: none;
          }
        }
      }
    }

    .chat-informent {
      position: absolute;
      top: 30%;
      left: 50%;
      transform: translate(-50%, -50%);
      text-align: center;
      z-index: 1;

      .chat-logoarea {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 40px;

        img {
          width: 70px;
          height: 45px;
        }

        span {
          font-size: 24px;
          font-weight: 500;
        }
      }
    }
  }
}

.sidebar-header img {
  width: 50%;
  height: 100%;
  object-fit: contain;
  position: relative;
  left: 60px;
  padding-bottom: 20px;
}

.chat-text {
  font-size: 15px;
  font-weight: 500;
  color: #606266;
  margin-top: 20px;
}

.register-area {
  width: 220px;
  height: 32px;
  margin: 0 auto;
  padding-bottom: 30px;

  .register-btn {
    width: 220px;
    height: 32px;
    border-radius: 10px;
  }
}

.user-center {
  position: absolute;
  bottom: 0;
  margin: 0 auto;
  display: flex;
  align-items: center;
  padding-bottom: 30px;
  padding-left: 15px;

  span {
    font-size: 32px;
    margin-left: 12px;
    color: #409EFF;
  }

  .el-button {
    margin-left: 25px;
  }
}


.auth-dialog {
  :deep(.el-dialog__header) {
    margin: 0;
    padding: 20px 24px;
  }

  :deep(.el-dialog__body) {
    padding: 20px 30px;
    width: 360px;
    height: 380px;

  }

  :deep(.el-tabs__nav-wrap) {
    &::after {
      display: none;
    }
  }

  :deep(.el-tabs__item) {
    font-size: 16px;
    padding: 0 30px;
    height: 50px;


    &.is-active {
      color: #409EFF;
      font-weight: 500;

    }
  }

  :deep(.el-tabs__active-bar) {
    height: 3px;
    background-color: #409EFF;

  }

  .el-form {
    padding: 20px 0;

    :deep(.el-form-item__label) {
      padding-right: 15px;
      color: #666;
    }

    :deep(.el-input__wrapper) {
      border-radius: 8px;
      padding: 0 15px;
      transition: all 0.3s;


      &.is-focus {
        box-shadow: 0 0 0 2px #409EFF inset;
      }
    }

    :deep(.el-icon) {
      font-size: 16px;
      margin-right: 8px;
      color: #999;

    }
  }

  .form-actions {
    margin-top: 30px;
    text-align: center;

    .el-button {
      width: 200px;
      height: 40px;
      font-size: 14px;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 5px 15px rgba(64, 158, 255, 0.2);
      }
    }
  }

  .dialog-footer {
    margin-top: 20px;
    text-align: center;
    border-top: 1px solid #eee;
    padding: 15px 0 0;

    .tip-text {
      color: #666;
      margin-right: 10px;
      font-size: 14px;
    }

    .el-button {
      font-size: 14px;
    }
  }
}

.register-area {
  .register-btn {
    width: 220px;
    height: 40px;
    border-radius: 20px;
    font-size: 14px;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 5px 15px rgba(64, 158, 255, 0.2);
    }
  }
}

.voice-input {
  text-align: right;
  width: 825px;

  .voice-btn {
    width: 48px;
    height: 48px;
    font-size: 20px;
    transition: all 0.3s ease;

    &:hover {
      transform: scale(1.1);
    }
  }
}

.input-area.has-messages {
  bottom: 100px;
  /* 调整输入区域位置避免重叠 */
}

.news-container {
  .GUET-introduce {
    margin-left: 10px;

    h1 {
      text-align: center;
    }

    h3 {
      font-size: 22px;
    }

    p {
      font-size: 20px;
    }
  }

  // flex: 1;
  // display: flex;
  .video-box {
    .video {
      height: 1000px;
    }
  }
}

.send-img {
  &:hover {
    transform: scale(1.2);
    transition: transform 0.3s ease;
  }
}
</style>
