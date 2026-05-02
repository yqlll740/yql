import Vue from 'vue'
import App from './App.vue'
import 'element-ui/lib/theme-chalk/index.css';
import ElementUI from 'element-ui';
import "font-awesome/css/font-awesome.min.css"
import axios from 'axios'
import global from './components/global.vue'
import router from './router'

Vue.prototype.global = global
Vue.config.productionTip = false

Vue.use(ElementUI);

new Vue({
  render: h => h(App),
  router
}).$mount('#app')
