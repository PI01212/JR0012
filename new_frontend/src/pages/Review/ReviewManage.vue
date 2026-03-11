<template>
  <div class="review-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="商品" prop="productId">
          <el-select 
            v-model="formInline.filterForm.productId" 
            placeholder="请选择商品" 
            filterable 
            clearable 
            @clear="findByLike"
            style="width: 250px;"
          >
            <el-option 
              v-for="product in productList" 
              :key="product.id" 
              :label="product.name" 
              :value="product.id"
            >
              <span style="float: left">{{ product.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px; margin-left: 10px;">
                ¥{{ product.price }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="评分" prop="rating">
          <el-select v-model="formInline.filterForm.rating" placeholder="请选择评分" clearable @clear="findByLike" style="width: 120px;">
            <el-option label="5 星" :value="5"></el-option>
            <el-option label="4 星" :value="4"></el-option>
            <el-option label="3 星" :value="3"></el-option>
            <el-option label="2 星" :value="2"></el-option>
            <el-option label="1 星" :value="1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="关键词" prop="keyword">
          <el-input placeholder="请输入评价内容关键词" v-model="formInline.filterForm.keyword" clearable
            @clear="findByLike" style="width: 200px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="findByLike" :loading="listLoading">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <!-- 表格区域 -->
      <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column label="用户信息" width="150" align="center">
          <template #default="scope">
            <div style="display: flex; align-items: center; gap: 8px;">
              <el-avatar 
                v-if="scope.row.userAvatar" 
                :src="scope.row.userAvatar" 
                size="small"
              />
              <el-avatar 
                v-else 
                :size="24"
                style="background-color: #409EFF;"
              >
                {{ scope.row.userName?.charAt(0) || '用' }}
              </el-avatar>
              <span>{{ scope.row.userName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="商品信息" min-width="200">
          <template #default="scope">
            <div style="display: flex; align-items: center; gap: 8px;">
              <el-image 
                v-if="scope.row.productCover"
                :src="scope.row.productCover" 
                style="width: 40px; height: 40px; cursor: pointer;"
                fit="cover"
              />
              <span style="flex: 1;">{{ scope.row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="120" align="center">
          <template #default="scope">
            <div class="rating-display">
              <el-rate 
                v-model="scope.row.rating" 
                disabled 
                show-score 
                text-color="#ff9900"
                :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="评价图片" width="100" align="center">
          <template #default="scope">
            <el-image 
              v-if="scope.row.imageUrls && scope.row.imageUrls.length > 0"
              :src="scope.row.imageUrls[0]" 
              :preview-src-list="scope.row.imageUrls"
              style="width: 60px; height: 60px; cursor: pointer;"
              fit="cover"
            />
            <span v-else>无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="reply" label="商家回复" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <div v-if="scope.row.hasReply">
              <el-tag type="success" size="small" style="margin-bottom: 4px;">已回复</el-tag>
              <div style="color: #333;">{{ scope.row.reply }}</div>
            </div>
            <div v-else style="color: #999; font-size: 12px;">
              <el-icon><QuestionFilled /></el-icon>
              <span style="margin-left: 4px;">暂无回复</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" icon="View" @click="viewDetail(scope.row)" plain>
                详情
              </el-button>
              <el-button 
                v-if="!scope.row.hasReply"
                type="warning" 
                icon="ChatDotRound" 
                @click="replyClick(scope.row)" 
                plain
              >
                回复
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

    <!-- 评价详情对话框 -->
    <el-dialog title="评价详情" v-model="detailDialog" width="70%" center>
      <el-descriptions :column="2" border v-if="detailForm">
        <el-descriptions-item label="评价 ID">{{ detailForm.id }}</el-descriptions-item>
        <el-descriptions-item label="用户信息">
          <div style="display: flex; align-items: center; gap: 8px;">
            <el-avatar 
              v-if="detailForm.userAvatar" 
              :src="detailForm.userAvatar" 
              size="small"
            />
            <el-avatar 
              v-else 
              :size="24"
              style="background-color: #409EFF;"
            >
              {{ detailForm.userName?.charAt(0) || '用' }}
            </el-avatar>
            <span>{{ detailForm.userName }}</span>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="商品信息" :span="2">
          <div style="display: flex; align-items: center; gap: 8px;">
            <el-image 
              v-if="detailForm.productCover"
              :src="detailForm.productCover" 
              style="width: 60px; height: 60px; cursor: pointer;"
              fit="cover"
            />
            <span style="flex: 1;">{{ detailForm.productName }}</span>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="评分" :span="2">
          <el-rate 
            v-model="detailForm.rating" 
            disabled 
            show-score 
            text-color="#ff9900"
            :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
          />
        </el-descriptions-item>
        <el-descriptions-item label="评价内容" :span="2">{{ detailForm.content }}</el-descriptions-item>
        <el-descriptions-item label="评价图片" :span="2">
          <div v-if="detailForm.imageUrls && detailForm.imageUrls.length > 0" style="display: flex; gap: 10px; flex-wrap: wrap;">
            <el-image 
              v-for="(url, index) in detailForm.imageUrls" 
              :key="index"
              :src="url" 
              :preview-src-list="detailForm.imageUrls"
              style="width: 100px; height: 100px; cursor: pointer;"
              fit="cover"
            />
          </div>
          <span v-else style="color: #999;">无评价图片</span>
        </el-descriptions-item>
        <el-descriptions-item label="商家回复" :span="2">
          <div v-if="detailForm.reply && detailForm.reply.trim() !== ''">
            <el-tag type="success" size="small" style="margin-bottom: 8px;">已回复</el-tag>
            <div style="white-space: pre-wrap; line-height: 1.8; padding: 15px; background: #f0f9eb; border-radius: 4px; border-left: 3px solid #67c23a;">
              {{ detailForm.reply }}
            </div>
          </div>
          <div v-else style="color: #999; font-size: 13px;">
            <el-icon><QuestionFilled /></el-icon>
            <span style="margin-left: 8px;">暂无回复</span>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailForm.createTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 回复评价对话框 -->
    <el-dialog title="回复评价" v-model="replyDialog" width="600px" center>
      <el-form :model="replyForm" ref="replyFormRef" label-width="100px">
        <el-form-item label="商品名称">
          <span>{{ replyForm.productName }}</span>
        </el-form-item>
        <el-form-item label="用户评价">
          <div style="max-height: 150px; overflow-y: auto; background: #f5f7fa; padding: 10px; border-radius: 4px;">
            <div style="margin-bottom: 8px;">
              <el-rate v-model="replyForm.rating" disabled show-score text-color="#ff9900" />
            </div>
            {{ replyForm.content }}
          </div>
        </el-form-item>
        <el-form-item label="回复内容" prop="reply">
          <el-input 
            v-model="replyForm.reply" 
            type="textarea" 
            :rows="5" 
            placeholder="请输入回复内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmReply">确认回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getReviewList, replyReview, adminDeleteReview } from '@/api/review'
import { getProductListForSelect } from '@/api/product'
import { useAuthStore } from '@/utils/auth'
import { Search, ChatDotRound, Delete, View, QuestionFilled } from '@element-plus/icons-vue'

export default {
  components: {
    Search,
    ChatDotRound,
    Delete,
    View,
    QuestionFilled
  },
  data() {
    return {
      list: null,
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      detailDialog: false,
      replyDialog: false,
      productList: [], // 商品列表用于下拉选择
      formInline: {
        filterForm: {
          productId: null,
          rating: null,
          keyword: ''
        }
      },
      detailForm: {
        id: '',
        userId: '',
        userName: '',
        productId: '',
        productName: '',
        rating: 0,
        content: '',
        imageUrls: [],
        reply: '',
        createTime: ''
      },
      replyForm: {
        id: '',
        productName: '',
        rating: 0,
        content: '',
        reply: ''
      },
      headers: {
        'Authorization': ''
      }
    }
  },
  created() {
    this.loadProductList()
    this.fetchData()
    const authStore = useAuthStore()
    this.headers.Authorization = authStore.userToken
  },
  methods: {
    // 加载商品列表
    loadProductList() {
      getProductListForSelect({ pageSize: 100 }).then(response => {
        console.log('商品列表响应:', response)
        const products = response.data?.records || response.data || []
        this.productList = products
        console.log('商品列表:', this.productList)
      }).catch(error => {
        console.error('获取商品列表失败:', error)
      })
    },
    fetchData() {
      this.listLoading = true
      getReviewList({
        productId: this.formInline.filterForm.productId,
        rating: this.formInline.filterForm.rating,
        keyword: this.formInline.filterForm.keyword,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }).then(response => {
        console.log('评价列表响应:', response)
        const reviews = response.data?.records || response.data || []
        this.list = reviews.map(item => ({
          ...item,
          userName: item.userNickname || `用户${item.userId}`,
          productName: item.productName || this.getProductName(item.productId),
          imageUrls: this.parseImageUrls(item.imageUrls),
          productCover: item.productCover,
          userAvatar: item.userAvatar,
          hasReply: !!item.reply && item.reply.trim() !== ''
        }))
        this.total = response.data?.total || reviews.length
        console.log('处理后评价数据:', {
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
    // 获取商品名称
    getProductName(productId) {
      const product = this.productList.find(p => p.id === productId)
      return product ? product.name : `商品${productId}`
    },
    parseImageUrls(imageUrls) {
      if (!imageUrls) return []
      if (Array.isArray(imageUrls)) return imageUrls
      try {
        return JSON.parse(imageUrls) || []
      } catch (e) {
        return []
      }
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
    viewDetail(row) {
      this.detailForm = {
        id: row.id,
        userId: row.userId,
        userName: row.userName,
        productId: row.productId,
        productName: row.productName,
        rating: row.rating,
        content: row.content,
        imageUrls: row.imageUrls,
        reply: row.reply,
        createTime: row.createTime
      }
      this.detailDialog = true
    },
    replyClick(row) {
      this.replyForm = {
        id: row.id,
        productName: row.productName,
        rating: row.rating,
        content: row.content,
        reply: ''
      }
      this.replyDialog = true
    },
    confirmReply() {
      if (!this.replyForm.reply || !this.replyForm.reply.trim()) {
        this.$message.error('请输入回复内容')
        return
      }
      this.listLoading = true
      replyReview(this.replyForm.id, this.replyForm.reply.trim()).then(response => {
        this.$message.success('回复成功')
        this.replyDialog = false
        this.replyForm.reply = ''
        this.fetchData()
      }).catch(error => {
        this.$message.error('回复失败：' + (error.message || '未知错误'))
      }).finally(() => {
        this.listLoading = false
      })
    },
    deleteClick(row) {
      this.$confirm(`确定要删除评价记录 "${row.id}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        adminDeleteReview(row.id)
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
    }
  }
}
</script>

<style lang="scss" scoped>
.review-container {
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

.rating-display {
  display: flex;
  justify-content: center;
  align-items: center;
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
</style>
