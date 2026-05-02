import VueRouter from "vue-router";
import Vue from "vue";
import calendar from '../components/calendar.vue'
import calendar2 from '../components/calendar2.vue'
import login from '../components/login.vue'
Vue.use(VueRouter)

const router = new VueRouter({
    routes:[
        {path:'/',redirect:'/calendar'},
        {path:'/calendar',component:calendar},
        {path:'/calendar2',component:calendar2},
        {path:'/login',component:login}
    ]
  })    

  export default router