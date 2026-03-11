<template>
  <div class="product-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="商品名称" prop="name">
          <el-input placeholder="请输入商品名称" v-model="formInline.filterForm.name" clearable
            @clear="findByLike"></el-input>
        </el-form-item>
        <el-form-item label="价格范围">
          <el-input-number v-model="formInline.filterForm.minPrice" placeholder="最低价" :min="0" :precision="2" 
            style="width: 120px;" />
          <span style="margin: 0 8px;">-</span>
          <el-input-number v-model="formInline.filterForm.maxPrice" placeholder="最高价" :min="0" :precision="2" 
            style="width: 120px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="findByLike" :loading="listLoading">查询</el-button>
          <el-button type="primary" icon="CirclePlus" @click="addDialog=true">添加</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <!-- 表格区域 -->
      <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="description" label="商品描述" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="price" label="价格" width="100" align="center" show-overflow-tooltip>
          <template #default="scope">
            <span>¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="100" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column prop="salesVolume" label="销量" width="100" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column prop="specifications" label="规格" width="120" align="center" show-overflow-tooltip></el-table-column>
        <el-table-column label="商品状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '上架' ? 'success' : 'info'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="商品图片" width="100" align="center">
          <template #default="scope">
            <el-image 
              v-if="scope.row.imageUrl"
              :src="scope.row.imageUrl" 
              :preview-src-list="[scope.row.imageUrl]"
              style="width: 60px; height: 60px; cursor: pointer;"
              fit="cover"
            />
            <span v-else>无图片</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" icon="Edit" @click="updateClick(scope.row)" plain>
                编辑
              </el-button>
              <el-button 
                :type="scope.row.status === '上架' ? 'warning' : 'success'" 
                :icon="scope.row.status === '上架' ? 'VideoPause' : 'VideoPlay'"
                @click="toggleStatusClick(scope.row)" 
                plain
              >
                {{ scope.row.status === '上架' ? '下架' : '上架' }}
              </el-button>
              <el-button type="danger" icon="Delete" @click="deleteClick(scope.row)" plain>
                删除
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页优化 -->
      <div class="pagination-container">
        <el-pagination 
          background 
          @size-change="handleSizeChange" 
          @current-change="handleCurrentChange"
          :current-page="pageNum" 
          :page-sizes="[10, 20, 50, 100]" 
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper" 
          :total="total"
        />
      </div>
    </el-card>

    <!-- 添加商品对话框 -->
    <el-dialog title="增加商品信息" v-model="addDialog" width="60%" center>
      <el-form :model="addForm" :rules="addrules" ref="addFormRef" label-width="100px" class="demo-ruleForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品名称：" prop="name">
              <el-input v-model="addForm.name" placeholder="请输入商品名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品规格：" prop="specifications">
              <el-input v-model="addForm.specifications" placeholder="如：5kg/箱"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品价格：" prop="price">
              <el-input-number v-model="addForm.price" :min="0" :precision="2" :step="0.1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品库存：" prop="stock">
              <el-input-number v-model="addForm.stock" :min="0" :step="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片：" prop="imageUrl">
          <div class="avatar-upload-container">
            <div class="avatar-wrapper" @click="triggerUpload">
              <img v-if="addForm.imageUrl" :src="addForm.imageUrl" class="user-avatar" alt="商品图片" />
              <div v-else class="empty-avatar">
                <el-icon :size="50"><Picture /></el-icon>
                <span>点击上传</span>
              </div>
              <div class="avatar-overlay" v-if="addForm.imageUrl">
                <span style="color: white; font-size: 12px;">点击更换</span>
              </div>
            </div>
            <el-upload
              ref="uploadRef"
              class="avatar-uploader"
              action="/api/common/file/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :on-error="handleFileError"
              :before-upload="beforeAvatarUpload"
              :headers="headers"
              :auto-upload="true"
            >
            </el-upload>
            <div class="upload-tip">
              <el-icon><InfoFilled /></el-icon>
              <span>支持 JPG/PNG 格式，大小不超过 2MB</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="商品描述：" prop="description">
          <el-input 
            v-model="addForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入商品描述"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addProduct">立即添加</el-button>
          <el-button @click="addDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 编辑商品对话框 -->
    <el-dialog title="编辑商品信息" v-model="updateDialog" width="60%" center>
      <el-form :model="updateForm" :rules="updaterules" ref="updateFormRef" label-width="100px" class="demo-ruleForm">
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品名称：" prop="name">
              <el-input v-model="updateForm.name" placeholder="请输入商品名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品规格：" prop="specifications">
              <el-input v-model="updateForm.specifications" placeholder="如：5kg/箱"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="商品价格：" prop="price">
              <el-input-number v-model="updateForm.price" :min="0" :precision="2" :step="0.1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="商品库存：" prop="stock">
              <el-input-number v-model="updateForm.stock" :min="0" :step="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品图片：" prop="imageUrl">
          <div class="avatar-upload-container">
            <div class="avatar-wrapper" @click="triggerUploadUpdate">
              <img v-if="updateForm.imageUrl" :src="updateForm.imageUrl" class="user-avatar" alt="商品图片" />
              <div v-else class="empty-avatar">
                <el-icon :size="50"><Picture /></el-icon>
                <span>点击上传</span>
              </div>
              <div class="avatar-overlay" v-if="updateForm.imageUrl">
                <span style="color: white; font-size: 12px;">点击更换</span>
              </div>
            </div>
            <el-upload
              ref="uploadUpdateRef"
              class="avatar-uploader"
              action="/api/common/file/upload"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :on-error="handleFileError"
              :before-upload="beforeAvatarUpload"
              :headers="headers"
              :auto-upload="true"
            >
            </el-upload>
            <div class="upload-tip">
              <el-icon><InfoFilled /></el-icon>
              <span>支持 JPG/PNG 格式，大小不超过 2MB</span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="商品描述：" prop="description">
          <el-input 
            v-model="updateForm.description" 
            type="textarea" 
            :rows="3" 
            placeholder="请输入商品描述"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="updateProduct">立即更新</el-button>
          <el-button @click="updateDialog = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script>
import { getProductList, addProduct, deleteProduct, updateProduct, updateProductStatus } from '@/api/product'
import { useAuthStore } from '@/utils/auth'
import { Picture, VideoPause, VideoPlay, InfoFilled } from '@element-plus/icons-vue'

export default {
  components: {
    Picture,
    VideoPause,
    VideoPlay,
    InfoFilled
  },
  data() {
    return {
      list: null,
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      addDialog: false,
      updateDialog: false,
      formInline: {
        filterForm: {
          name: '',
          category: '',
          minPrice: null,
          maxPrice: null
        }
      },
      addForm: {
        name: '',
        description: '',
        categoryId: null,
        price: 0,
        stock: 0,
        specifications: '',
        status: '上架',
        imageUrl: '',
        salesVolume: 0
      },
      addrules: {
        name: [
          { required: true, message: '请输入商品名称', trigger: 'blur' }
        ],
        price: [
          { required: true, message: '请输入商品价格', trigger: 'blur' }
        ],
        stock: [
          { required: true, message: '请输入商品库存', trigger: 'blur' }
        ],
        specifications: [
          { required: true, message: '请输入商品规格', trigger: 'blur' }
        ]
      },
      headers: {
        'Authorization': ''
      },
      updateForm: {
        id: '',
        name: '',
        description: '',
        categoryId: null,
        price: 0,
        stock: 0,
        specifications: '',
        status: '上架',
        imageUrl: '',
        salesVolume: 0
      },
      updaterules: {
        name: [
          { required: true, message: '请输入商品名称', trigger: 'blur' }
        ],
        price: [
          { required: true, message: '请输入商品价格', trigger: 'blur' }
        ],
        stock: [
          { required: true, message: '请输入商品库存', trigger: 'blur' }
        ],
        specifications: [
          { required: true, message: '请输入商品规格', trigger: 'blur' }
        ]
      }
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
      getProductList({
        pageNum: this.pageNum,
        pageSize: this.pageSize,
        filterForm: this.formInline.filterForm
      }).then(response => {
        console.log('完整响应结构:', response)
        // 根据后端返回的数据结构调整：response.data.records 和 response.data.total
        this.list = response.data?.records || []
        this.total = response.data?.total || 0
        console.log('处理后数据:', {
          list: this.list,
          total: this.total
        })
      }).catch(error => {
        this.$message.error('数据加载失败：' + (error.message || '未知错误'))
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
    findByLike() {
      this.pageNum = 1
      this.fetchData()
    },
    addProduct() {
      this.$refs.addFormRef.validate((valid) => {
        if (valid) {
          addProduct(this.addForm).then(response => {
            this.$message.success('添加成功')
            this.addDialog = false
            this.fetchData()
            this.resetForm()
          }).catch(error => {
            this.$message.error('添加失败：' + (error.message || '未知错误'))
          })
        } else {
          this.$message.error('请填写完整信息')
        }
      })
    },
    handleAvatarSuccess(response, file) {
      console.log('文件上传响应:', response)
      if (response.code === 200) {
        if (this.addDialog) {
          this.addForm.imageUrl = response.data
        } else if (this.updateDialog) {
          this.updateForm.imageUrl = response.data
        }
        this.$message.success('图片上传成功')
      } else {
        this.$message.error(response.msg || '图片上传失败')
      }
    },
    handleFileError(err, file, fileList) {
      console.error('文件上传错误:', err)
      this.$message.error('图片上传失败，请重试')
    },
    triggerUpload() {
      // 触发添加对话框的文件上传
      this.$refs.uploadRef.$el.querySelector('input[type="file"]').click()
    },
    triggerUploadUpdate() {
      // 触发编辑对话框的文件上传
      this.$refs.uploadUpdateRef.$el.querySelector('input[type="file"]').click()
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
        description: '',
        categoryId: null,
        price: 0,
        stock: 0,
        specifications: '',
        status: '上架',
        imageUrl: '',
        salesVolume: 0
      }
      if (this.$refs.addFormRef) {
        this.$refs.addFormRef.resetFields()
      }
    },
    updateClick(row) {
      this.updateForm = { ...row }
      this.updateDialog = true
    },
    updateProduct() {
      this.$refs.updateFormRef.validate((valid) => {
        if (valid) {
          updateProduct(this.updateForm).then(response => {
            this.$message.success('更新成功')
            this.updateDialog = false
            this.fetchData()
          }).catch(error => {
            this.$message.error('更新失败：' + (error.message || '未知错误'))
          })
        } else {
          this.$message.error('请填写完整信息')
        }
      })
    },
    deleteClick(row) {
      this.$confirm(`确定要删除商品 "${row.name}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteProduct(row.id)
          .then(response => {
            this.$message.success('删除成功')
            this.fetchData()
          })
          .catch(error => {
            this.$message.error('删除失败：' + (error.message || '未知错误'))
          })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },
    toggleStatusClick(row) {
      const newStatus = row.status === '上架' ? '下架' : '上架'
      const action = row.status === '上架' ? '下架' : '上架'
      this.$confirm(`确定要${action}商品 "${row.name}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        updateProductStatus(row.id, newStatus)
          .then(response => {
            this.$message.success(`${action}成功`)
            this.fetchData()
          })
          .catch(error => {
            this.$message.error(`${action}失败：` + (error.message || '未知错误'))
          })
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
  width: 200px;
  height: 200px;
  margin: 0 auto 10px;
  border: 1px dashed #dcdfe6;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  
  &:hover .avatar-overlay {
    opacity: 1;
  }
}

.avatar-upload-container {
  text-align: center;
  
  .upload-tip {
    margin-top: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 6px;
    color: #909399;
    font-size: 12px;
  }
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
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.avatar-uploader {
  display: none;
}

.delete-confirm-dialog {
  .el-message-box__headerbtn {
    display: none;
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
