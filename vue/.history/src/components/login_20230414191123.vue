<template>
  <div class="login">
    <div id="text1"><i class="el-icon-date fa-1g"></i>智能排班系统</div>
    <div id="text2"><i class="fa fa-circle-o fa-1g"></i>简洁</div>
    <div id="text3"><i class="fa fa fa-thumbs-o-up fa-1g"></i>便捷</div>
    <div id="text4"><i class="fa fa-cog fa-1g"></i>高效</div>
    <div id="text5">--极简页面</div>
    <div id="text6">--分组查询</div>
    <div id="text7">--轻松操作</div>
    <div id="text8">一款值得信赖的高性价比排班工具</div>
    <div id="text9"><i class="fa fa-calendar fa-rotate-45"></i> <br></div>
    <div id="text10"><i class="fa fa-pencil fa-rotate-45 fa-flip-horizontal"></i> <br></div>
    <div id="text11"><i class="fa fa-users fa-rotate-45 fa-flip-horizontal"></i> <br></div>
    <div class="mylogin" align="center">
      <h4>登录</h4>
      <el-form
        :model="loginForm"
        :rules="loginRules"
        ref="loginForm"
        label-width="0px"
      >
        <el-form-item label="" prop="account" style="margin-top: 10px">
          <el-row>
            <el-col :span="2">
              <span class="el-icon-s-custom"></span>
            </el-col>
            <el-col :span="22">
              <el-input
                class="inps"
                placeholder="账号"
                v-model="loginForm.account"
              >
              </el-input>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item label="" prop="passWord">
          <el-row>
            <el-col :span="2">
              <span class="el-icon-lock"></span>
            </el-col>
            <el-col :span="22">
              <el-input
                class="inps"
                type="password"
                placeholder="密码"
                v-model="loginForm.passWord"
              ></el-input>
            </el-col>
          </el-row>
        </el-form-item>
        <el-form-item style="margin-top: 55px">
          <el-button type="primary" round class="submitBtn" @click="submitForm"
            >登录
          </el-button>
        </el-form-item>
        <!-- <div class="unlogin">
          <router-link :to="{ path: '/forgetpwd' }"> 忘记密码? </router-link>
          |
          <router-link :to="{ path: '/register' }">
            <a href="register.vue" target="_blank" align="right">注册新账号</a>
          </router-link> -->
        <!-- </div> -->
      </el-form>
    </div>
  </div>
</template>

<script>
import { mapMutations } from "vuex";
import axios from 'axios';
import { response } from "express";

export default {
name: "Login",
data: function () {
  return {
    loginForm: {
      account: "",
      passWord: "",
    },
    loginRules: {
      account: [{ required: true, message: "请输入账号", trigger: "blur" }],
      passWord: [{ required: true, message: "请输入密码", trigger: "blur" }],
    },
  };
},

methods: {
  ...mapMutations(["changeLogin"]),
  submitForm() {
    const userAccount = this.loginForm.account;
    const userPassword = this.loginForm.passWord;
    if (!userAccount) {
      return this.$message({
        type: "error",
        message: "账号不能为空！",
      });
    }
    if (!userPassword) {
      return this.$message({
        type: "error",
        message: "密码不能为空！",
      });
    }
    
    console.log("用户输入的账号为：", userAccount);
    console.log("用户输入的密码为：", userPassword);
    // if(userAccount=='001'&&userPassword=='123456'){
    //          this.$router.push("/calendar")
    //         alert('log in!')
    // }
          axios.post("http://localhost:8080/login",
          
          {
            account:userAccount,
            password:userPassword
          }
        
       ).then((response)=>{
        console.log(response.data)
          if(response.data=='wokers'){
            this.$router.push("/calendar2")
          }
          else if(response.data=='administrators'){
            this.$router.push("/calendar")
          }
          else{
            alert('登陆失败，账号或密码错误！')
          }

        
        })
  
  },
},
};
</script>

<style>
/* .login {
  width: 100vw;
  padding: 0;
  margin: 0;
  height: 100vh;
  font-size: 16px;
  background-position: left top;
  background-color: #242645;
  color: #fff;
  font-family: "Source Sans Pro";
  position: relative;
} */
.login {
  width: 100%;
  left:0;
  top:0;
  height: 100%;
  font-size: 16px;
  background-image: linear-gradient(
    90deg,
    white,
    rgba(65, 137, 239, 0.911)
  );
  background-size: 400%;
  animation: myanimation 5s infinite;
  font-family: "Source Sans Pro";
  position: fixed;
}
@keyframes myanimation{
0%{
  background-position: 0% 50%;
}
50%{
  background-position: 100% 50%;
}
100%{
  background-position: 0% 50%;
}
}

.mylogin {
  width: 240px;
  height: 280px;
  position: absolute;
  top: 24%;
  right: 13%;
  margin: auto;
  padding: 50px 40px 40px 40px;
  box-shadow: -15px 15px 15px rgba(173, 192, 245, 0.7);
  opacity: 1;
  background-color: rgb(241, 246, 251);
  border-top-left-radius: 20px;
  border-top-right-radius: 20px;
  border-bottom-left-radius:20px; 
  border-bottom-right-radius: 20px;
  /* background: linear-gradient(
    230deg,
    rgba(53, 57, 74, 0) 0%,
    rgb(249, 250, 251) 30%
  ); */
}

.inps input {
  border: none;
  color: rgb(10, 10, 10);
  background-color: transparent;
  font-size: 12px;
}

.submitBtn {
  background-color: transparent;
  color: #39f;
  width: 200px;
}
#text1 {
 color: rgba(65, 137, 239, 0.911);
 font-size:50px;
 font-weight:700;
 text-transform: uppercase;
 left:5%;
 top:8%;
 position:absolute;
 font-family:'Courier New', Courier, monospace
}
#text2 {
 color: rgba(65, 137, 239, 0.911);
 font-size:80px;
 font-weight:800;
 text-transform: uppercase;
 left:12%;
 top:25%;
 position:absolute;
 font-family:'Courier New', Courier, monospace
}
#text3 {
 color:  rgba(65, 137, 239, 0.911);
 font-size:80px;
 font-weight:800;
 text-transform: uppercase;
 left:23%;
 top:45%;
 position:absolute;
 font-family:'Courier New', Courier, monospace
}
#text4 {
 color: rgba(65, 137, 239, 0.911);
 font-size:80px;
 font-weight:800;
 text-transform: uppercase;
 left:35%;
 top:65%;
 position:absolute;
 font-family:'Courier New', Courier, monospace
}
#text5 {
 color: rgba(65, 137, 239, 0.911);
 font-size:30px;
 font-weight:800;
 text-transform: uppercase;
 left:28%;
 top:35%;
 position:absolute;
 font-family:'Courier New', Courier, monospace
}
#text6 {
 color: rgba(65, 137, 239, 0.911);
 font-size:30px;
 font-weight:800;
 text-transform: uppercase;
 left:39%;
 top:55%;
 position:absolute;
 font-family:'Courier New', Courier, monospace
}
#text7 {
 color:  rgba(65, 137, 239, 0.911);
 font-size:30px;
 font-weight:800;
 text-transform: uppercase;
 left:51%;
 top:75%;
 position:absolute;
 font-family:'Courier New', Courier, monospace
}
#text8 {
 color: rgba(65, 137, 239, 0.911);
 font-size:20px;
 font-weight:800;
 text-transform: uppercase;
 left:75%;
 top:85%;
 position:absolute;
}
#text9 {
 color: rgba(108, 168, 253, 0.911);
 font-size:500px;
 font-weight:800;
 text-transform: uppercase;
 left:61%;
 top:-10%;
 position:absolute;
}
#text10 {
 color: rgba(108, 168, 253, 0.911);
 font-size:200px;
 font-weight:800;
 text-transform: uppercase;
 left:48%;
 top:10%;
 position:absolute;
}
#text11 {
 color: rgba(108, 168, 253, 0.911);
 font-size:200px;
 font-weight:800;
 text-transform: uppercase;
 left:6%;
 top:50%;
 position:absolute;
}
</style>