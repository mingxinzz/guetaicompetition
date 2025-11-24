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
      <div class="news-box" @click="toNews">
        <img src="@/assets/资讯.svg" alt="" class="news-icon">
        <span class="news-text">桂电资讯</span>
        <img src="@/assets/向右箭头.svg" alt="" class="news-right">
      </div>
      <el-scrollbar class="history-scroll">
        <el-menu class="history-list">
          <el-menu-item v-for="(session, index) in chatHistory" :key="index" @click="loadChat(index)">
            <span class="history-title">{{ session.title }}</span>
            <el-button type="danger" icon="Delete" circle class="delete-btn" @click.stop="deleteChat(index)" />
          </el-menu-item>
        </el-menu>
      </el-scrollbar>
    </el-aside>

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
              <!-- 使用v-if判断是否显示图片 -->
              <img v-if="message.imageData" :src="message.imageData" class="message-image" alt="上传的图片" />
              <pre v-else>{{ message.text }}</pre>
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
          <span>我是桂电千问，很高兴能和你一起聊天！</span>
        </div>
        <div class="chat-text">我可以帮你写代码、读文件、写作各种创意内容，请把你的任务交给我吧~</div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area" :class="{ 'has-messages': messages.length > 1 }">
        <div class="input-area2">
          <el-input v-model="userInput" placeholder="给GUET AI一个问题吧~" @keyup.enter="sendMessage" class="input-box"
            clearable>
            <!-- 上传图片功能 -->
            <template #prefix>
              <el-upload :http-request="upload" :on-success="handleSuccess" :on-error="handleError" :limit="1">
                <el-button type="primary" class="pic-identify">
                  上传图片
                </el-button>
                <!-- <template #tip></template> -->
              </el-upload>
            </template>
            <!-- 发送按钮 -->
            <template #append>
              <el-button type="primary" @click="sendMessage" :loading="sending" class="send-btn" title="发送">
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <div class="news-container" v-show="newsFlag">
      <div class="GUET-introduce">
        <h1>桂电简介</h1>
        <p>嘿，朋友！让我来给你好好讲讲我的学校——桂林电子科技大学，简称"桂电"。这可是个充满活力和机遇的地方，下面我就带你一起走进桂电的世界。</p>
        <h3>历史沿革：从工业摇篮到信息时代</h3>
        <p>桂电的历史可以追溯到1960年，那是一个激情燃烧的岁月，国家工业建设如火如荼。学校最初隶属于第四机械工业部，后来又经历了电子工业部、机械电子工业部等
          多次管理体制的转变。2000年，学校管理体制转为中央与地方共建、以地方管理为主。2006年，经教育部批准，正式更名为桂林电子科技大学。</p>
        <p>在桂电的发展历程中，得到了党和国家领导人的高度重视。1990年，时任中共中央总书记江泽民同志亲临学校视察，并题词"为发展电子工业培养更多的合格人才"，这不仅是对桂电的肯定，更是对学校未来发展的殷切期望。</p>
        <h3>学科专业：电子信息领域的璀璨明珠</h3>
        <p>
          桂电的学科专业设置紧密围绕电子信息领域，形成了以工为主，工、管、文、理、经、法、艺多学科协调发展的格局。学校现有本科专业73个，其中国家级一流专业建设点23个，通过工程教育认证专业19个。电子信息工程、通信工程、计算机科学与技术等专业，不仅是桂电的王牌专业，也在国内同类专业中具有很高的知名度和影响
          力。</p>
        <p>
          桂电的电子信息类专业课程设置非常务实，注重与行业的接轨。比如，电子信息工程专业的学生在校期间就能接触到华为、中兴等知名企业的实际项目，为毕业后迅速适应职场打下坚实的基础。学校的实验室配备了先进的仪器设备，为学生提供了良好的实践平台。在这里，你可以亲手搭建机器人、编写程序、设计电路，真正实现理论与实践的完美结合。
        </p>
        <h3>师资力量：学术与实践的双重保障</h3>
        <p>桂电拥有一支实力雄厚的师资队伍，其中不乏国家级教学名师、享受国务院特殊津贴专家等。老师们不仅在学术上造诣深厚，还非常注重学生的成长和发展。他们采用启发式、讨论式等多种教学方法，激发学生的学习兴趣和创新思维。</p>
        <p>在桂电，你还能感受到浓厚的学术氛围。学校经常邀请国内外知名学者来校讲学，举办各类学术讲座和研讨会。这些活动不仅拓宽了学生的视野，也为师生之间的学术交流提供了良好的平台。</p>
        <h3>科研实力：创新驱动，服务社会</h3>
        <p>桂电在科研方面也取得了显著的成绩。学校入选了"卓越工程师教育培养计划"、"新工科研究与实践项目"等多项国家级科研项目。近年来，桂电承担了大量国家级、省部级科研项目，科研成果丰硕。</p>
        <p>学校的科研工作紧密围绕国家和地方的经济社会发展需求，特别是在电子信息、智能制造等领域，为地方经济发展做出了重要贡献。桂电还与众多企业建立了长期稳定的合作关系，通过产学研合作，将科研成果转化为实际生产力。</p>
        <h3>就业升学：广阔的前景，无限的可能</h3>
        <p>桂电的毕业生就业率常年保持在90%以上，尤其是在电子信息类专业，很多学生毕业后顺利进入华为、中兴、阿里巴巴等一线知名企业。学校还与众多企业建立了实习基地，为学生提供了丰富的实习机会。</p>
        <p>除了就业，桂电的升学率也很高。每年都有不少同学考上国内外知名高校的研究生，继续深造。学校还积极鼓励学生参加各类学科竞赛和创新创业活动，培养学生的实践能力和创新精神，为未来的发展打下坚实的基础。</p>
        <h3>校园环境：山水之间的知识殿堂</h3>
        <p>
          桂电的校园环境可以用"美如画"来形容。学校位于世界著名的山水旅游名城——桂林市，这里山清水秀，景色宜人。桂电的主校区花江校区，更是将自然美景与现代建筑完美融合。漫步在校园中，你可以欣赏到四季变换的美景，呼吸到清新的空气，仿佛置身于一个天然的大氧吧。
        </p>
        <p>学校的硬件设施也相当完善，图书馆、体育馆、实验室等一应俱全。图书馆藏书丰富，为学生提供了良好的学习资源。体育馆设施先进，满足了学生多样化的体育锻炼需求。</p>
        <h3>校园生活：丰富多彩，充满活力</h3>
        <p>在桂电，你不仅可以学到专业知识，还能享受到丰富多彩的校园生活。学校有各类学生社团100多个，涵盖了学术科技、文化艺术、体育健身等多个领域。无论你对什么感兴趣，都能找到属于自己的社团。</p>
        <p>校园文化活动也是丰富多彩，科技文化节、校园歌手大赛、运动会等各类活动贯穿全年。这些活动不仅丰富了学生的课余生活，也为大家提供了展示自我的舞台。</p>
        <h3>未来展望：砥砺前行，再创辉煌</h3>
        <p>如今，桂电正朝着建设成为国内一流、国际知名的高水平大学的目标迈进。学校将继续秉承"以人为本、奉献社会"的理念，努力培养更多适应社会需求的高素质人才。</p>
        <p>未来，桂电将进一步加强学科建设，提升科研水平，拓展国际合作与交流，为学生的成长和发展提供更广阔的平台。我们相信，在全体师生的共同努力下，桂电的明天一定会更加美好！</p>
        <p>这就是我们的学校——桂林电子科技大学，一个充满梦想与希望的地方。如果你对电子信息领域感兴趣，欢迎加入桂电，一起开启美好的大学生活！</p>
      </div>
      <!-- <div class="video-box"><video src="@/assets/guet.mp4" class="video" controls></video></div> -->
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted, toRaw } from "vue";
import { ElMessage } from "element-plus";
import axios from 'axios';

const userInput = ref("");
const messages = reactive([
  { flag: true }
]);
const chatHistory = reactive([]);
const sending = ref(false);
const scrollbar = ref(null);
let newsFlag = ref(false);
// const messagesFlagToFalse = () => {
//   messages[0].flag = false;
// };
// const messagesFlagToTrue = () => {
//   messages[0].flag = true;
// }

//百度 AI 接口的 access_token
const baiduToken = '24.83e92c897cb21ed8c7caf95b8e6aa170.2592000.1745319850.282335-118144160';

const upload = (options) => {
  const file = options.file;

  // 创建一个新的FileReader来读取图片文件
  const reader = new FileReader();
  reader.readAsDataURL(file);
  reader.onload = async () => {
    const base64Image = reader.result; // 保留完整的base64字符串用于显示
    const base64ForAPI = reader.result.split(',')[1]; // 去除前缀 "data:image/jpeg;base64," 用于API调用
    const urlEncodedImage = encodeURIComponent(base64ForAPI);

    try {
      // 添加图片到聊天界面
      messages.push({
        sender: "user",
        timestamp: new Date().getTime(),
        imageData: base64Image // 存储图片的base64数据用于显示
      });
      scrollToBottom();

      // 调用百度植物识别接口
      const response = await axios.post(
        `https://aip.baidubce.com/rest/2.0/image-classify/v1/plant?access_token=${baiduToken}`,
        `image=${urlEncodedImage}&baike_num=1`,
        {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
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
}

// 上传成功回调
const handleSuccess = (response) => {
  ElMessage.success('上传并识别成功');
  scrollToBottom();
  // console.log('response', response)
  const data = '图像中的植物最有可能是' + response.result[0].baike_info.description;
  messages.push({
    text: data,
    sender: "bot",
    timestamp: new Date().getTime(),
  });
  scrollToBottom();
};

// 上传失败回调
const handleError = (error) => {
  ElMessage.error('上传或识别失败');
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
  newsFlag.value = true;
  if (messages.length > 1) {
    const title = messages[1].text ? messages[1].text.substring(0, 12) : "新对话";
    chatHistory.push({
      title,
      messages: [...messages],
    });

    messages.splice(1, messages.length);
  }
}
const sendMessage = async () => {
  const text = userInput.value.trim();
  if (!text) return;

  messages.push({
    text,
    sender: "user",
    timestamp: new Date().getTime(),
  });

  userInput.value = "";
  scrollToBottom();

  try {
    sending.value = true;
    const response = await fetch("http://localhost:11434/api/generate", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        model: "deepseek-r1",
        prompt: text,
        stream: false,
      }),
    });

    if (!response.ok) throw new Error("请求失败");

    const data = await response.json();
    messages.push({
      text: data.response,
      sender: "bot",
      timestamp: new Date().getTime(),
    });
    scrollToBottom();
  } catch (error) {
    ElMessage.error("消息发送失败: " + error.message);
  } finally {
    sending.value = false;
  }
};

const scrollToBottom = () => {
  nextTick(() => {
    if (scrollbar.value) {
      scrollbar.value.setScrollTop(scrollbar.value.wrapRef.scrollHeight);
    }
  });
};

const newChat = () => {
  newsFlag.value = false;

  if (messages.length > 1) {
    // 对于包含图片或文本的消息，获取适当的标题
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
    // messagesFlagToTrue();
  }
};

const loadChat = async (index) => {

  newsFlag.value = false
  // messages.splice(1, messages.length, ...chatHistory[index].messages);
  console.log(chatHistory[index - 1].id)
  messages.splice(1, messages.length);
  topicId = chatHistory[index].id;
  const response = await axios.get('/api/ai',
    {
      params: {
        topicId
      }
    }
  )
  scrollToBottom();
};

const deleteChat = (index) => {
  chatHistory.splice(index, 1);
  ElMessage.success("删除成功");
};
</script>

<style lang="scss" scoped>
.main-container {
  display: flex;
  background: #ffffff;

  .sidebar {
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
      height: calc(90vh - 120px);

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
            font-size: 14px;
            box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);

            pre {
              margin: 0;
              white-space: pre-wrap;
              font-family: inherit;
            }

            .message-image {
              max-width: 100%;
              max-height: 300px;
              border-radius: 4px;
            }
          }

          .bot-bubble {
            background: #ffffff;
            color: #303133;
            border-radius: 0 12px 12px 12px;
          }

          .user-bubble {
            background: #409eff;
            color: white;
            border-radius: 12px 0 12px 12px;
          }
        }
      }
    }

    .input-area {
      background: #ffffff;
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

      &:not(.has-messages) {
        top: 50%;
        transform: translate(-50%, -50%);
      }

      &.has-messages {
        bottom: 20px;
        top: auto;
      }

      .input-area2 {
        width: 800px;
        height: 112px;
        padding: 10px;
        background: #ececec;
        border-radius: 24px;
        display: flex;
        align-items: center;

        .input-box {
          width: 780px;
          height: 56px;
          font-size: inherit;
          line-height: inherit;
          font-family: inherit;
          position: relative;

          :deep(.el-input__prefix) {
            background: #ececec;
            box-shadow: none;
            transition: background 0.3s ease;
            position: absolute;
            top: 70%;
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

.send-img {
  &:hover {
    transform: scale(1.2);
    transition: transform 0.3s ease;
  }
}
</style>
