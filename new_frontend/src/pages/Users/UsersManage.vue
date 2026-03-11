<template>
  <div class="product-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="用户名称" prop="username">
          <el-input placeholder="请输入用户名称" v-model="formInline.filterForm.username" clearable
            @clear="findByLike"></el-input>
        </el-form-item>
        <el-form-item label="用户地址" prop="address">
          <el-input placeholder="请输入用户地址" v-model="formInline.filterForm.address" clearable
            @clear="findByLike"></el-input>
        </el-form-item>
        <el-form-item label="用户邮箱" prop="email">
          <el-input placeholder="请输入用户邮箱" v-model="formInline.filterForm.email" clearable
            @clear="findByLike"></el-input>
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="formInline.filterForm.role" placeholder="请选择角色" clearable @clear="findByLike" style="width: 150px">
            <el-option label="普通用户" value="user"></el-option>
            <el-option label="管理员" value="admin"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="findByLike" :loading="listLoading">查询</el-button>
          <el-button type="primary" icon="el-icon-circle-plus-outline" @click="addDialog=true">添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <!-- 表格区域 -->
      <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading"
        :height="tableHeight">
        <!-- 表格列优化 -->
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="account" label="用户账号" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="username" label="用户名" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="address" label="用户地址" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="email" label="用户邮箱" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="role" label="角色" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'primary'">
              {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <!-- 修改为编辑和删除按钮 -->
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" icon="el-icon-edit" @click="updateClick(scope.row)" plain>
                编辑
              </el-button>
              <el-button type="danger" icon="el-icon-delete" @click="deleteClick(scope.row)" plain>
                删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页优化 -->
      <div class="pagination-container">
        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :current-page="pageNum" :page-sizes="[10, 20, 50, 100]" :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper" :total="total"></el-pagination>
      </div>
    </el-card>
    <!-- 添加商品对话框 -->
    <el-dialog title="增加商品信息" v-model="addDialog" width="50%" center>
      <el-form :model="addForm" :rules="addrules" ref="addFormRef" label-width="100px" class="demo-ruleForm">
        <el-form-item label="用户账号：" prop="account">
          <el-input v-model="addForm.account"></el-input>
        </el-form-item>
        <el-form-item label="用户名：" prop="username">
          <el-input v-model="addForm.username"></el-input>
        </el-form-item>
        <el-form-item label="用户地址：" prop="address">
          <el-input v-model="addForm.address"></el-input>
        </el-form-item>
        <el-form-item label="用户邮箱：" prop="email">
          <el-input v-model="addForm.email"></el-input>
        </el-form-item>
        <el-form-item label="角色：" prop="role">
          <el-select v-model="addForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="普通用户" value="user"></el-option>
            <el-option label="管理员" value="admin"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addUser">立即添加</el-button>
          <el-button @click="addDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
    <!-- 编辑商品对话框，可根据需求添加 -->
    <el-dialog title="编辑商品信息" v-model="updateDialog" width="50%" center>
      <el-form :model="updateForm" :rules="updaterules" ref="updateFormRef" label-width="100px" class="demo-ruleForm">
        <el-form-item label="用户账号：" prop="account">
          <el-input v-model="updateForm.account" disabled></el-input>
        </el-form-item>
        <el-form-item label="用户名：" prop="username">
          <el-input v-model="updateForm.username"></el-input>
        </el-form-item>
        <el-form-item label="用户地址：" prop="address">
          <el-input v-model="updateForm.address"></el-input>
        </el-form-item>
        <el-form-item label="用户邮箱：" prop="email">
          <el-input v-model="updateForm.email"></el-input>
        </el-form-item>
        <el-form-item label="角色：" prop="role">
          <el-select v-model="updateForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="普通用户" value="user"></el-option>
            <el-option label="管理员" value="admin"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updateUser">立即更新</el-button>
          <el-button @click="updateDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>
<script>
import { getUserList,addUser,deleteUser,updateUser } from '@/api/user1'
import { useAuthStore } from '@/utils/auth'

export default {
  filters: {
    statusFilter(status) {
      const statusMap = {
        published: 'success',
        draft: 'gray',
        deleted: 'danger'
      }
      return statusMap[status]
    }
  },
  data() {
    return {
      list: null,
      listLoading: true,
      total: 100,
      pageNum: 1,
      pageSize: 10,
      addDialog: false,
      editDialog: false, // 编辑对话框显示状态
      formInline: {
        filterForm: {
          username:'',
          account:'',
          address:'',
          email:'',
          role:''
        }
      },
      addForm: {
        account: '',
        username: '',
        address: '',
        email: '',
        role: 'user'
      },
      addrules: {
        account: [
          { required: true, message: '请输入用户账号', trigger: 'blur' }
        ],
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        address: [
          { required: true, message: '请输入用户地址', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入用户邮箱', trigger: 'blur' }
        ]
      },
      headers: {
        'Authorization': ''
      },

      updateDialog: false,
      updateForm: {
        id: '',
        username: '',
        account:'',
        email:'',
        address:'',
        role: ''
      },

    }
  },
  created() {
    this.fetchData()
    const authStore = useAuthStore()
    this.headers.Authorization = authStore.userToken
  },
  methods: {
    fetchData() {
      this.listLoading = true
      getUserList({
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        filterForm: this.formInline.filterForm
      }).then(response => {
        console.log('完整响应结构:', response) // 调试用
        // 修正数据提取逻辑
        this.list = response.data?.rows || []  // 使用rows而不是list
        this.total = response.data?.total || 0
        // 调试输出
        console.log('处理后数据:', {
          list: this.list,
          total: this.total
        })
      }).catch(error => {
        this.$message.error('数据加载失败: ' + (error.message || '未知错误'))
        console.error('错误详情:', error)
      }).finally(() => {
        this.listLoading = false
      })
    },
    handleSizeChange(pageSize) {
      this.pageSize = pageSize
      this.fetchData()
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.fetchData()
    },
    // 每一列按钮事件处理
    handleClick(row) {
      console.log(row)
    },
    findByLike() {
      // 查询功能
      this.fetchData()
    },
    // 编辑商品方法，可根据需求完善
    handleEdit(row) {
      this.editDialog = true
      // 初始化编辑表单数据
      // this.editForm = { ...row }
    },

    addUser() {
      this.$refs.addFormRef.validate((valid) => {
        if (valid) {
          addUser(this.addForm).then(response => {
            this.$message.success('添加成功')
            this.addDialog = false
            this.fetchData()
          }).catch(error => {
            this.$message.error('添加失败: ' + (error.message || '未知错误'))
          })
        } else {
          this.$message.error('请填写完整信息')
        }
      })
    },
    handleAvatarSuccess(response, file) {
      if (response.code === 200) {
        if (this.addDialog) {
          this.addForm.image = response.data;
        } else if (this.updateDialog) {
          this.updateForm.image = response.data;
        }
        this.$message.success('图片上传成功');
      } else {
        this.$message.error(response.msg || '图片上传失败');
      }
    },
    
    beforeAvatarUpload(file) {
      const isImage = file.type.startsWith('image/')
      const isLt2M = file.size / 1024 / 1024 < 2
      
      if (!isImage) {
        this.$message.error('只能上传图片文件')
      }
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB')
      }
      
      return isImage && isLt2M
    },
    resetForm() {
      this.addForm = {
        name: '',
        price: '',
        stock: '',
        image: ''
      }
      this.$refs.addFormRef.resetFields()
    },
    updateClick(row) {
      //console.log(row);
      this.updateForm = row;
      this.updateForm.account = row.account;
      this.updateForm.username = row.username;
      this.updateForm.address = row.address;
      this.updateForm.email = row.email;
      this.updateDialog = true;
    },
    updateUser() {
      this.$refs.updateFormRef.validate((valid) => {
        if (valid) {
          updateUser(this.updateForm).then(response => {
            this.$message.success('更新成功')
            this.updateDialog = false
            this.fetchData()
          }).catch(error => {
            this.$message.error('更新失败: ' + (error.message || '未知错误'))
          })
        } else {
          this.$message.error('请填写完整信息')
        }
      })
    },
// 删除按钮点击事件
deleteClick(row) {
  this.$confirm(`确定要删除用户 "${row.username}" 吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 调用删除商品的 API
    deleteUser(row.id)
      .then(response => {
        this.$message.success('删除成功')
        this.fetchData() // 删除成功后重新加载数据
      })
      .catch(error => {
        this.$message.error('删除失败: ' + (error.message || '未知错误'))
      })
    console.log('删除操作已提交:', row.id)
  }).catch(() => {
    this.$message.info('已取消操作')
  })
}
  }
}
</script>
<style lang="scss" scoped>
.product-container {
  padding: 20px;
  
  .search-card {
    margin-bottom: 20px;
    
    ::v-deep .el-card__body {
      padding: 20px;
    }
    
    .el-form-item {
      margin-bottom: 0;
    }
  }
  
  .table-card {
    ::v-deep .el-card__body {
      padding: 0;
      color: black;
    }
    
    .el-table {
      font-size: 14px;
      
      th {
        background-color: #f5f7fa;
      }
    }
    
    .pagination-container {
      padding: 16px;
      text-align: right;
    }
  }
}

// 按钮组间距优化
.el-button-group {
  .el-button {
    margin: 0 3px;
    
    &:first-child {
      margin-left: 0;
    }
    
    &:last-child {
      margin-right: 0;
    }
  }
}
.avatar-wrapper {
  position: relative;
  width: 270px;
  height: 270px;
  margin: 0 auto;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  overflow: hidden;
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.empty-avatar {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #8c939d;
}

.avatar-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.5);
  padding: 10px;
  text-align: center;
}

.avatar-uploader {
  display: inline-block;
}
.delete-confirm-dialog {
  .el-message-box__headerbtn {
    display: none; /* 隐藏右上角关闭按钮 */
  }
  
  .el-message-box__btns {
    text-align: center;
    
    .el-button {
      min-width: 100px;
      padding: 10px 20px;
      
      &--danger {
        background-color: #f56c6c;
        border-color: #f56c6c;
        color: white;
        
        &:hover {
          background-color: #f78989;
          border-color: #f78989;
        }
      }
    }
  }
}
</style>