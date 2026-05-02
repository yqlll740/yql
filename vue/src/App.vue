<template>
  <div id="app">
    <!-- <router-view v-if="isRresh"></router-view> -->
   <!-- <calendar></calendar> -->
   <!-- <div>  -->
   <!-- <router-link to="./login" id="backtologin">退出登陆</router-link>
   <router-link to="./calendar2" id="calendar2">calendar2</router-link> -->
  <router-view></router-view>
<!-- </div> -->
   <!-- <daydatepicker></daydatepicker>
  <calendar2></calendar2>
  <login></login> -->
  </div>
</template>

<script>
import calendar from './components/calendar.vue'
import calendar2 from './components/calendar2.vue'
import login from './components/login.vue'

export default {
  name: 'App',
  components: {
   calendar,
   calendar2,
   login
  },
  data:function(){
    return{
      isRresh: true

        }
       
      },
      provide() {
    return {
      refresh: this.refresh
    }
  },
  methods: {
    refresh() {
      this.isRresh = false;
      this.$nextTick(() => {
        this.isRresh = true;
      })
    }
  }
    }  
  
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;

}

.el-table {

width: 100%;

display: flex;

flex-direction: column;}

.el-table__body-wrapper {

flex: 1;

    }


</style>
