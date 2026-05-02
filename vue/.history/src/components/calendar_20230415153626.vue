<template>
  <div class="weekstable" margin="auto">
   <el-container>  
   <div>
    <router-link to="/login" id="backtologin">退出登陆</router-link>
   </div>
   <div id="mode">
    <i class="fa fa-user-plus fa-1g"></i>
    管理员模式
   </div>
   <el-header> 
     <i class="el-icon-date"></i>
     智能排班系统
     <el-divider></el-divider>
   </el-header> 

   <el-main>

     <el-tabs v-model="activeName" @tab-click="handleClick">
       <el-tab-pane label="风尚中心店" name="first" >
         
       <el-tabs type="border-card">
 <el-tab-pane label="按周查看">

  <weekdatepicker align="right" :pickerstore="this.store" @sendfunc="getMsgFormSon"  @sendvalue1="getmyvalue1" 
    ref="weekdatepicker"></weekdatepicker>
   <h2></h2>
   <el-table :data="tableData" border 
   :cell-style = "tableRowClassName"
   stripe style="width: 100%" >
 <el-table-column type="index" v-if="columnList.length > 0" label="班次" :width="50" align="center"/>
 <el-table-column
   v-for="column in columnList"
   :prop="column.prop"
   :label="column.label"
   :key="column.label"

   align="center"
 >
 <template #header>
     <!-- 段落：show为true -->
     <p >
       {{column.label}} 
       <!-- <i class="el-icon-edit-outline" @click="column.show = false"></i> -->
     </p>
     <!-- 输入框：show为false -->
     <!-- <el-input
       size="mini"
       v-show="!column.show"
       v-model="column.label"
       @blur="column.show = true">
     </el-input> -->
   </template>

   <!-- 自定义表项/单元格内容 -->
   <template #default="scope">
     <!-- 双击文字或点击修改图标以更改"show"属性 -->
     <!-- scope.row为元数据，column.col为该列的'键' -->
     <p v-show="scope.row[column.prop].show" @dblclick="scope.row[column.prop].show = false">
       {{scope.row[column.prop].content}} 
       <!-- <i class="el-icon-edit-outline" @click="scope.row[column.prop].show = false"/> -->
     </p>
     <!-- 失去焦点时更改"show"属性，显示文本 -->
     <el-input
       type="textarea"
       :autosize="{minRows:2,maxRows:4}"
       v-show="!scope.row[column.prop].show"
       v-model="scope.row[column.prop].content"
       @blur="scope.row[column.prop].show=true,editmytable()"
     
     />
   </template>
</el-table-column>
<template slot="empty">
        <el-empty image-size="350" border></el-empty>
      </template>

</el-table>

 </el-tab-pane>

 <el-tab-pane label="按日查看">
   
   <daydatepicker align="right" :pickerstore="this.store" @sendfunc="getMsgFormSon2" @sendvalue2="getmyvalue2"
     ref="daydatepicker"></daydatepicker>
   <h2></h2>

   <el-table :data="tableData2" 
   :cell-style = "yourStyle"
   stripe style="width: 100% "
   border>
 <el-table-column type="index" v-if="columnList2.length > 0" label="班次" :width="50" align="center"/>
 <el-table-column
   v-for="col in columnList2"
   :prop="col.prop"
   :label="col.label"
   :key="col.prop"
   :width="45"
   align="center"
 >

</el-table-column>
<template slot="empty">
        <el-empty image-size="350" ></el-empty>
      </template>
</el-table>

 </el-tab-pane>

</el-tabs>

</el-tab-pane>
<el-tab-pane label="成都锦华路万达广场店" name="second" >
 <el-tabs type="border-card">
 <el-tab-pane label="按周查看">
    
  <weekdatepicker align="right" :pickerstore="this.store" @sendfunc="getMsgFormSon"  @sendvalue1="getmyvalue1" 
    ref="weekdatepicker"></weekdatepicker>


   <h2></h2>

   <el-table :data="tableData" border 
   :cell-style = "tableRowClassName"
   stripe style="width: 100%" >
     <el-table-column type="index" v-if="columnList.length > 0" label="班次" :width="50" align="center"/>
 <el-table-column
   v-for="column in columnList"
   :prop="column.prop"
   :label="column.label"
   :key="column.label"
   align="center"
 >
 <template #header>
    
     <p>
       {{column.label}} 
      
     </p>
   
   </template>

  
   <template #default="scope">
    
     <p v-show="scope.row[column.prop].show" @dblclick="scope.row[column.prop].show = false">
       {{scope.row[column.prop].content}} 
      
     </p>
     
     <el-input
       type="textarea"
       :autosize="{minRows:2,maxRows:4}"
       v-show="!scope.row[column.prop].show"
       v-model="scope.row[column.prop].content"
       @blur="scope.row[column.prop].show=true,editmytable()"
     
     />
   </template>
</el-table-column>
<template slot="empty">
        <el-empty image-size="350"></el-empty>
      </template>
</el-table>

 </el-tab-pane>

 <el-tab-pane label="按日查看">
   
   <daydatepicker align="right"  
  
   :pickerstore="this.store" @sendfunc="getMsgFormSon2" @sendvalue2="getmyvalue2" 
   ref="daydatepicker"></daydatepicker>
   <h2></h2>

   <el-table :data="tableData2" border 
   :cell-style = "yourStyle"
   stripe style="width: 100% font-family:Arial">
   
    <el-table-column  v-if="columnList2.length > 0" type="index" label="班次" :width="50" align="center"/>
 <el-table-column
   v-for="col in columnList2"
   :prop="col.prop"
   :label="col.label"
   :key="col.prop"
   :width="45"
   align="center"
 >

</el-table-column>
<template slot="empty">
        <el-empty image-size="350"></el-empty>
      </template>
</el-table>

 </el-tab-pane>

</el-tabs>
 </el-tab-pane>
   <el-tab-pane label="优客城市奥莱店" name="third">
     
     <el-tabs type="border-card">
 <el-tab-pane label="按周查看">
    
  <weekdatepicker align="right" :pickerstore="this.store" @sendfunc="getMsgFormSon"  @sendvalue1="getmyvalue1" 
    ref="weekdatepicker"></weekdatepicker>
    

   <h2></h2>

   <el-table :data="tableData" border 
   :cell-style = "tableRowClassName"
   stripe style="width: 100%" >
     <el-table-column type="index" v-if="columnList.length > 0" label="班次" :width="50" align="center"/>
    <el-table-column
   v-for="column in columnList"
   :prop="column.prop"
   :label="column.label"
   :key="column.prop"
   align="center"
 >
 <!-- :key="Math.random()" -->
 <template #header>
    
     <p>
       {{column.label}} 
      
     </p>
   
   </template>

  
   <template #default="scope">
    
     <p v-show="scope.row[column.prop].show" @dblclick="scope.row[column.prop].show = false">
       {{scope.row[column.prop].content}} 
      
     </p>
     
     <el-input
       type="textarea"
       :autosize="{minRows:2,maxRows:4}"
       v-show="!scope.row[column.prop].show"
       v-model="scope.row[column.prop].content"
       @blur="scope.row[column.prop].show=true,editmytable()"
     
     />
   </template>
</el-table-column>
<template slot="empty">
        <el-empty image-size="350"></el-empty>
      </template>
</el-table>

 </el-tab-pane>

 <el-tab-pane label="按日查看">
   
   <daydatepicker align="right" 
   :pickerstore="this.store" @sendfunc="getMsgFormSon2"  @sendvalue2="getmyvalue2" 
   ref="daydatepicker" ></daydatepicker>
   <h2></h2>

   <el-table :data="tableData2" border 
   :cell-style = "yourStyle"
   stripe style="width: 100% font-family:Arial">
 <el-table-column  v-if="columnList2.length > 0" type="index" label="班次" :width="50" align="center"/>
 <el-table-column
   v-for="col in columnList2"
   :prop="col.prop"
   :label="col.label"
   :key="col.prop"
   :width="45"
   align="center"
 >

</el-table-column>
<template slot="empty">
        <el-empty image-size="350"></el-empty>
      </template>
</el-table>

 </el-tab-pane>

</el-tabs>
     </el-tab-pane>
</el-tabs>

</el-main>
</el-container>
</div>
 </template>
  
 
 <script>
 import daydatepicker from '../components/daydatepicker.vue'
 import weekdatepicker from '../components/weekdatepicker.vue'
 import global from '../components/global.vue'

 import axios from 'axios'
   export default {
     name:'calendar',
     components: {
       daydatepicker,
       weekdatepicker,
       global
      },
     data() {
       return {
         activeName: 'first',
         columnList: [
         ],          
         columnList2: [
         ],
         tableData: [
       ],
       
       tableData2:[

       ],
         count:0,
         valueNO1: '',
         valueNO2:'',
         list :[],
         store:1
       }
     },
     methods: {
       handleClick(tab, event) {
       console.log(tab, event);
       if (tab.name == 'first') {
         this.store=1
        //  alert(this.store)
         this.$refs.weekdatepicker.setstore(this.store)
         this.$refs.daydatepicker.setstore(this.store)

          this.$refs.weekdatepicker.sendmsg2()
          this.$refs.daydatepicker.sendmsg2()
          // alert(this.store)
         this.refresh()
       } else if (tab.name == 'second'){
         this.store=2
        //  alert(this.store)
         this.$refs.weekdatepicker.setstore(this.store)
         this.$refs.daydatepicker.setstore(this.store)

          this.$refs.weekdatepicker.sendmsg2()
          this.$refs.daydatepicker.sendmsg2()
          // alert(this.store)
         this.refresh()
       }else if (tab.name == 'third'){
         this.store=3
        //  alert(this.store)
         this.$refs.weekdatepicker.setstore(this.store)
        this.$refs.daydatepicker.setstore(this.store)

          this.$refs.weekdatepicker.sendmsg2()
          this.$refs.daydatepicker.sendmsg2()
          // alert(this.store)
         this.refresh()
       }
     },
   getMsgFormSon(resdata){
               this.tableData = resdata.tableData
               this.columnList= resdata.columnList
                this.valueNO1 = resdata.day
              console.log(resdata.columnList)
              console.log(this.columnList)
           },
  getMsgFormSon2(resdata){
             this.tableData2 = resdata.tableData2;
       this.columnList2 = resdata.columnList2;
       this.list = resdata.colList;
      //  this.valueNO2 = resdata.day
    
   },
   getmyvalue1(){
    this.columnList=[]          
    this.tableData=[]
       
   },
   getmyvalue2(){
    this.columnList2=[]          
    this.tableData2=[]
   },
   yourStyle({row, column, rowIndex, columnIndex}){  
       const color = ["#FAFAD2","#98FB98","#AFEEEE","#B0C4DE","#FFC0CB"]
       for(var i = 0;i<=this.list.length;i++){
         if(rowIndex===i){
           for(var j=this.list[i][0];j<=this.list[i][1];j++){
             if(columnIndex===j) return "background:"+color[this.list[i][2]%4];
           }
         }
           
       }
   },
   tableRowClassName({row, rowIndex}) {
        if (rowIndex%2 === 1) {
          return "background: #FFFFFF";
        } else if (rowIndex%2 === 0) {
          return "background: #F8F8FF";
        }
        return '';
      },
   editmytable(){
     console.log(this.valueNO1)
     axios.post("http://localhost:8080/save",
     
     {
       "DataTable":this.tableData,
       "day":this.valueNO1,
       "secretKey":"123456",
       "columnList":this.columnList,
       "sid":this.store
       }
      ).then((response)=>{
         
         this.tableData=response.data.tableData
         this.refresh()
       })
   }
}
   }
 </script>
<style lang="less" scoped>

/deep/ .el-table{
   .cell {
       white-space: pre-wrap;
   }
   width: 100%;

display: flex;

flex-direction: column;

.el-table__body-wrapper {

flex: 1;

    }
}

.el-header {
   background-color:rgba(253, 253, 253, 0.015);
   color: rgba(65, 137, 239, 0.911);
   text-align: left;
   line-height: 60px;
   font-size: x-large;
   font-weight: small;
  
   font-family:'Franklin Gothic Medium', 'Arial Narrow', Arial, sans-serif

 }
.el-divider{
    margin: 8px 0;
}
.type1{
   display: inline-block;
}

#backtologin{
color:rgba(65, 137, 239, 0.911);
font-size: 14px;
position:absolute;
top:8%;
right: 3%;
}

#mode{
color:rgba(65, 137, 239, 0.911);
font-size: 15px;
position:absolute;
top:8%;
right: 8%;
}

.el-table {

width: 100%;

display: flex;

flex-direction: column;

.el-table__body-wrapper {

flex: 1;

    }
}
</style>