<template>
  <div class="block">
      <div style="float:left">
        
        <span class="demonstration">
          <i class="fa fa-calendar fa-1x"></i>
          周览排班表</span>
       
      </div>
      
       <!-- <el-input class="type1" v-model="input" style="width:9%" size=small placeholder="请输入员工姓名"></el-input>
      <el-row class="type1">
    <el-button  type="primary" round size=small @click="person()">查询个人</el-button>
  </el-row> -->

  <template>
    <el-select @change="inquire()" v-model="sltvalue"  placeholder="个性化查询">
    <el-option
      v-for="item in options"
      :key="item.sltvalue"
      :label="item.label"
      :value="item.sltvalue"
      :disabled="item.disabled"
      @click.native="inquire()">
    </el-option>
  </el-select>

      <el-date-picker @change="sendmsg()" style="margin-left: 20px;"
        v-model="value1"
        :key="this.pickerstore"
        type="week"
        format="yyyy 第 WW 周"
        placeholder="选择周">
      </el-date-picker>
    </template>
    <el-dialog title="本周工时分布情况" :visible.sync="dialogTableVisible" center>
  <el-table :data="gridData">
    <el-table-column property="name" label="姓名" width="80"></el-table-column>
    <el-table-column property="monday" label="周一" width="80"></el-table-column>
    <el-table-column property="tuesday" label="周二" width="80"></el-table-column>
    <el-table-column property="wednesday" label="周三" width="80"></el-table-column>
    <el-table-column property="thursday" label="周四" width="80"></el-table-column>
    <el-table-column property="friday" label="周五" width="80"></el-table-column>
    <el-table-column property="saturday" label="周六" width="80"></el-table-column>
    <el-table-column property="sunday" label="周日" width="80"></el-table-column>
    <el-table-column property="total" label="总计" width="80"></el-table-column>
    
  </el-table>
</el-dialog>
    </div>
    
  </template>
  
  <script>
  import axios from 'axios';

    export default {
     
      data() {
        return {
          value1:'',

          input:'',
          options: [{
          sltvalue: '选项1',
          label: '个人查询'
        }, {
          sltvalue: '选项2',
          label: '工时清单',
          disabled: false
        }],
        sltvalue: '',
        gridData: [{
          name: '王小虎',
          monday:'1小时',
          tuesday:'1小时',
          wednesday:'1小时',
          thursday:'1小时',
          friday:'1小时',
          saturday:'1小时',
          sunday:'1小时',
          total:'1小时',
        },{
          name: '王小虎',
          monday:'1小时',
          tuesday:'1小时',
          wednesday:'1小时',
          thursday:'1小时',
          friday:'1小时',
          saturday:'1小时',
          sunday:'1小时',
          total:'1小时',
        },{
          name: '王小虎',
          monday:'1小时',
          tuesday:'1小时',
          wednesday:'1小时',
          thursday:'1小时',
          friday:'1小时',
          saturday:'1小时',
          sunday:'1小时',
          total:'1小时',
        },{
          name: '王小虎',
          monday:'1小时',
          tuesday:'1小时',
          wednesday:'1小时',
          thursday:'1小时',
          friday:'1小时',
          saturday:'1小时',
          sunday:'1小时',
          total:'1小时',
        },{
          name: '王小虎',
          monday:'1小时',
          tuesday:'1小时',
          wednesday:'1小时',
          thursday:'1小时',
          friday:'1小时',
          saturday:'1小时',
          sunday:'1小时',
          total:'1小时',
        },{
          name: '王小虎',
          monday:'1小时',
          tuesday:'1小时',
          wednesday:'1小时',
          thursday:'1小时',
          friday:'1小时',
          saturday:'1小时',
          sunday:'1小时',
          total:'1小时',
        }],
        dialogTableVisible: false,
          
        };
      },
      props:['pickerstore'],
      inject: ["refresh"],
      methods: {
        open() {
      this.$prompt(
                '请输入关键词：', 
                '提示',
                {
                    confirmButtonText: '确定',
                    cancelButtonText: '取消',
                  
                    inputValue: '姓名/编号/职位',
                    inputErrorMessage: '输入不能为空',
                    inputValidator: (value) => {       // 点击按钮时，对文本框里面的值进行验证
                        if(!value) {
                            return '输入不能为空';
                        }
                    },
                    // callback:function(action, instance){
                    //     if(action === 'confirm'){
                    //         // do something...
                    //         console.log(instance.inputValue);
                    //     }
                    // }
                }).then(({value}) => {
                    console.log(value);
                    // TO DO DO ...
                    if(this.value1==''){
              alert("请先选择日期")
            }
            else{
              // alert(value)
      axios.get("http://localhost:8080/CalByWeekAndEmp",{
            params:
            {
            name:value,
            sid:this.pickerstore,
            day:this.value1
            }
          }
         ).then((response)=>{
            
            this.$emit('sendfunc',response.data)
            this.refresh()
          })
    }
                }).catch((err) => {
                    console.log(err);
                }); 
      },
        inquire(){
        if(this.sltvalue=='选项1'){
          this.open();
        }
        if(this.sltvalue=='选项2'){
          axios.get("http://localhost:8080/WorkTime",{
            params:
            {
            sid:this.pickerstore,
            day:this.value1
            }
          }
         ).then((response)=>{
            
            this.gridData=response.gridData
            
            this.refresh()
          })
        
          this.dialogTableVisible = true
        }
      },
  //       person(){
  //           if(this.value1==''){
  //             alert("请先选择日期")
  //           }
  //           else{
  //     axios.get("http://localhost:8080/CalByWeekAndEmp",{
  //           params:
  //           {
  //           name:this.input,
  //           sid:this.pickerstore,
  //           day:this.value1
  //           }
  //         }
  //        ).then((response)=>{
            
  //           this.$emit('sendfunc',response.data)
  //           this.refresh()
  //         })
  //   }
  // },
        sendmsg2(){
          // alert('enter sendmsg2')
          if(this.global.stay[this.pickerstore-1]=='0'){
            // alert('if')
            this.$emit('sendvalue1')
            }
          else{
            // alert('else')
            this.value1=this.global.stay[this.pickerstore-1]
            // alert(this.pickerstore)        
            // alert(this.value1)
           console.log(this.value1);
           console.log(this.pickerstore)
          // alert(this.pickerstore)
           axios.get("http://localhost:8080/CalByWeek",{
            params:
            {
            sid:this.pickerstore,
            day:this.value1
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
          this.global.stay[this.pickerstore-1]=this.value1
           
           console.log(this.value1);
           console.log(this.pickerstore)
         
           axios.get("http://localhost:8080/CalByWeek",{
            params:
            {
            sid:this.pickerstore,
            day:this.value1
            }
          }
         ).then((response)=>{
            
            this.$emit('sendfunc',response.data)
            
            this.refresh()
          })
        }
    }, 

    
    }
  

  </script>
  
  <style lang="less" scoped>
  /deep/.demonstration{
      color: rgba(65, 137, 239, 0.911);
      text-align: left;
      line-height: 50px;
      font-size:large;
      font-weight: large;
      font-family:'Franklin Gothic Medium', 'Arial Narrow', Arial, sans-serif 
  }
  .daypicker{
      line-height: 10px;
  
  }
  .type1{
    display: inline-block;
}
  </style>