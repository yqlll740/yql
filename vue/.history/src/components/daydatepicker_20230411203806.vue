<template>
  <div class="block">
    <div style="float:left">
    
    <span class="demonstration">
      <i class="fa fa-calendar fa-1x"></i>
      日览排班表</span>
   
  </div>

<el-input class="type1" v-model="input" style="width:9%" size=small placeholder="请输入员工姓名"></el-input>
      <el-row class="type1">
    <el-button  type="primary" round size=small @click="person()">查询个人</el-button>
  </el-row>


    <el-date-picker @change="sendmsg() "
      v-model="value2"
      :key="this.pickerstore"
      type="date"
      placeholder="选择日期">
    </el-date-picker>
  
  </div>
</template>

<script>
import axios from 'axios';
  export default {
    data() {
      return {
        value2: '',
        input:''
      };
    },
    props:['pickerstore'],
  inject: ["refresh"],
  methods: {
    person(){
            if(this.value1==''){
              alert("请先选择日期")
            }
            else{
      axios.get("http://localhost:8080/CalByWeekAndEmp",{
            params:
            {
            name:this.input,
            sid:this.pickerstore,
            day:this.value2
            }
          }
         ).then((response)=>{
            
            this.$emit('sendfunc',response.data)
            this.refresh()
          })
    }
  },
        sendmsg2(){
          // alert('enter sendmsg2')
          if(this.global.stay2[this.pickerstore-1]=='0'){
            // alert('if')
            this.$emit('sendvalue2',)
            }
          else{
            // alert('else')
            this.value2=this.global.stay2[this.pickerstore-1]
            // alert(this.pickerstore)        
            // alert(this.value1)
           console.log(this.value2);
           console.log(this.pickerstore)
          // alert(this.pickerstore)
           axios.get("http://localhost:8080/CalByWeek",{
            params:
            {
            sid:this.pickerstore,
            day:this.value2
            }
          }
         ).then((response)=>{
            
            this.$emit('sendfunc',response.data)
            
            this.refresh()
          })
        }
    },
    setstore(storefromcal){
          this.pickerstore=storefromcal
          
        },

    sendmsg(){
      if(this.value2==''){
            this.$emit('sendvalue2',)
            }
      else{
      console.log(this.value2)
       console.log(this.pickerstore)
       this.$emit('sendvalue2',this.value2)
       axios.get("http://localhost:8080/CalByDay",{
        params:
        {
        sid:this.pickerstore,
        day:this.value2
        }
      }
     ).then((response)=>{
      console.log(response.data)
           this.$emit('sendfunc',response.data)
           this.refresh()
           
       })
      }
},
// person(){
//         if(this.value1=''){
//           alert("请先选择日期")
//         }
//         else{
//   axios.post("http://localhost:8080/CalByWeekAndEmp",{
//         params:
//         {
//         name:this.input,
//         sid:this.pickerstore,
//         day:this.value1
//         }
//       }
//      ).then((response)=>{
        
//         this.$emit('sendfunc',response.data)
//         this.refresh()
//       })
// }
//}

}
  };
</script>

<style lang="less" scoped>
/deep/.demonstration{
  color: rgba(65, 137, 239, 0.911);
  text-align: left;
  line-height: 50px;
  font-size:large;
  font-weight: medium;
  font-family:'Franklin Gothic Medium', 'Arial Narrow', Arial, sans-serif 
}
.daypicker{
  line-height: 10px;

}
.type1{
  display: inline-block;
}
</style>