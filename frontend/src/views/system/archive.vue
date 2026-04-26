<template>
  <div class="archive-container">
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <span>搜索条件</span>
        </div>
      </template>
      
      <el-form :model="searchForm" :inline="true" label-width="80px">
        <el-form-item label="员工姓名">
          <el-input v-model="searchForm.name" placeholder="请输入员工姓名" clearable style="width: 150px;" />
        </el-form-item>
        <el-form-item label="工号">
          <el-input v-model="searchForm.employeeNo" placeholder="请输入工号" clearable style="width: 150px;" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="searchForm.deptId" placeholder="请选择部门" clearable style="width: 150px;">
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px;">
            <el-option label="在职" :value="1" />
            <el-option label="离职" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetForm">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>人员档案列表</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="showAddDialog">
              <el-icon><Plus /></el-icon>
              新增档案
            </el-button>
            <el-button type="success" size="small" @click="handleImport">
              <el-icon><Upload /></el-icon>
              导入
            </el-button>
            <el-button type="warning" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="archiveList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="100">
          <template #default="{ row }">
            <el-avatar :size="32" :src="row.avatar" style="margin-right: 8px;" />
            {{ row.name }}
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            <el-tag :type="row.gender === 1 ? 'primary' : 'danger'" size="small">
              {{ row.gender === 1 ? '男' : '女' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="idCard" label="身份证号" width="180">
          <template #default="{ row }">
            {{ row.idCard ? maskIdCard(row.idCard) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="positionName" label="岗位" width="120" />
        <el-table-column prop="entryDate" label="入职日期" width="120" />
        <el-table-column prop="workAge" label="司龄(年)" width="100">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.workAge || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="warning" link size="small" @click="handleContract(row)">
              合同
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-form :model="archiveForm" :rules="archiveRules" ref="archiveRef" label-width="100px">
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="工号" prop="employeeNo">
                  <el-input v-model="archiveForm.employeeNo" placeholder="请输入工号" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="archiveForm.name" placeholder="请输入姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="性别" prop="gender">
                  <el-radio-group v-model="archiveForm.gender">
                    <el-radio :value="1">男</el-radio>
                    <el-radio :value="2">女</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="身份证号" prop="idCard">
                  <el-input v-model="archiveForm.idCard" placeholder="请输入身份证号" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="出生日期" prop="birthDate">
                  <el-date-picker
                    v-model="archiveForm.birthDate"
                    type="date"
                    placeholder="选择出生日期"
                    style="width: 100%;"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="archiveForm.phone" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="archiveForm.email" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="婚姻状况" prop="maritalStatus">
                  <el-select v-model="archiveForm.maritalStatus" placeholder="请选择" style="width: 100%;">
                    <el-option label="未婚" :value="1" />
                    <el-option label="已婚" :value="2" />
                    <el-option label="离异" :value="3" />
                    <el-option label="丧偶" :value="4" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="民族" prop="nation">
                  <el-input v-model="archiveForm.nation" placeholder="请输入民族" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="政治面貌" prop="politicalStatus">
                  <el-select v-model="archiveForm.politicalStatus" placeholder="请选择" style="width: 100%;">
                    <el-option label="中共党员" :value="1" />
                    <el-option label="中共预备党员" :value="2" />
                    <el-option label="共青团员" :value="3" />
                    <el-option label="群众" :value="4" />
                    <el-option label="其他" :value="5" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="户籍地" prop="nativePlace">
              <el-input v-model="archiveForm.nativePlace" placeholder="请输入户籍地" />
            </el-form-item>
            <el-form-item label="现住址" prop="address">
              <el-input v-model="archiveForm.address" placeholder="请输入现住址" />
            </el-form-item>
            <el-form-item label="紧急联系人" prop="emergencyContact">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-input v-model="archiveForm.emergencyContact" placeholder="姓名" />
                </el-col>
                <el-col :span="12">
                  <el-input v-model="archiveForm.emergencyPhone" placeholder="联系电话" />
                </el-col>
              </el-row>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="工作信息" name="work">
          <el-form :model="archiveForm" label-width="100px">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="所属部门" prop="deptId">
                  <el-select v-model="archiveForm.deptId" placeholder="请选择部门" style="width: 100%;">
                    <el-option
                      v-for="dept in deptList"
                      :key="dept.id"
                      :label="dept.name"
                      :value="dept.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="岗位" prop="positionId">
                  <el-select v-model="archiveForm.positionId" placeholder="请选择岗位" style="width: 100%;">
                    <el-option
                      v-for="pos in positionList"
                      :key="pos.id"
                      :label="pos.name"
                      :value="pos.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="职级">
                  <el-select v-model="archiveForm.level" placeholder="请选择职级" style="width: 100%;">
                    <el-option label="P1-初级" :value="1" />
                    <el-option label="P2-中级" :value="2" />
                    <el-option label="P3-高级" :value="3" />
                    <el-option label="P4-资深" :value="4" />
                    <el-option label="P5-专家" :value="5" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="员工类型">
                  <el-select v-model="archiveForm.employeeType" placeholder="请选择" style="width: 100%;">
                    <el-option label="全职" :value="1" />
                    <el-option label="兼职" :value="2" />
                    <el-option label="实习" :value="3" />
                    <el-option label="外包" :value="4" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="入职日期" prop="entryDate">
                  <el-date-picker
                    v-model="archiveForm.entryDate"
                    type="date"
                    placeholder="选择入职日期"
                    style="width: 100%;"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="试用期">
                  <el-input-number v-model="archiveForm.probationMonths" :min="0" :max="6" label="月" />
                  <span style="margin-left: 8px;">个月</span>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="转正日期">
                  <el-date-picker
                    v-model="archiveForm.regularDate"
                    type="date"
                    placeholder="选择转正日期"
                    style="width: 100%;"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="状态" prop="status">
                  <el-radio-group v-model="archiveForm.status">
                    <el-radio :value="1">在职</el-radio>
                    <el-radio :value="0">离职</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="20" v-if="archiveForm.status === 0">
              <el-col :span="12">
                <el-form-item label="离职日期">
                  <el-date-picker
                    v-model="archiveForm.resignDate"
                    type="date"
                    placeholder="选择离职日期"
                    style="width: 100%;"
                    value-format="YYYY-MM-DD"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="离职原因">
                  <el-select v-model="archiveForm.resignReason" placeholder="请选择" style="width: 100%;">
                    <el-option label="个人原因" :value="1" />
                    <el-option label="薪资原因" :value="2" />
                    <el-option label="发展原因" :value="3" />
                    <el-option label="家庭原因" :value="4" />
                    <el-option label="其他" :value="5" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="教育背景" name="education">
          <el-form :model="archiveForm" label-width="100px">
            <el-table :data="archiveForm.educationList" style="width: 100%; margin-bottom: 16px;">
              <el-table-column type="index" label="序号" width="60" />
              <el-table-column prop="school" label="学校" />
              <el-table-column prop="major" label="专业" width="150" />
              <el-table-column prop="education" label="学历" width="100">
                <template #default="{ row }">
                  {{ getEducationText(row.education) }}
                </template>
              </el-table-column>
              <el-table-column prop="degree" label="学位" width="100">
                <template #default="{ row }">
                  {{ getDegreeText(row.degree) }}
                </template>
              </el-table-column>
              <el-table-column prop="startDate" label="开始日期" width="120" />
              <el-table-column prop="endDate" label="结束日期" width="120" />
              <el-table-column label="操作" width="100">
                <template #default="{ $index }">
                  <el-button type="danger" link size="small" @click="removeEducation($index)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" size="small" @click="addEducation">
              <el-icon><Plus /></el-icon>
              添加教育经历
            </el-button>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="工作经历" name="experience">
          <el-form :model="archiveForm" label-width="100px">
            <el-table :data="archiveForm.experienceList" style="width: 100%; margin-bottom: 16px;">
              <el-table-column type="index" label="序号" width="60" />
              <el-table-column prop="company" label="公司" />
              <el-table-column prop="position" label="职位" width="150" />
              <el-table-column prop="startDate" label="开始日期" width="120" />
              <el-table-column prop="endDate" label="结束日期" width="120" />
              <el-table-column prop="description" label="工作描述" min-width="200" />
              <el-table-column label="操作" width="100">
                <template #default="{ $index }">
                  <el-button type="danger" link size="small" @click="removeExperience($index)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-button type="primary" size="small" @click="addExperience">
              <el-icon><Plus /></el-icon>
              添加工作经历
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="人员档案详情" width="800px">
      <el-tabs v-model="detailTab">
        <el-tab-pane label="基本信息" name="basic">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="工号">{{ currentArchive.employeeNo }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ currentArchive.name }}</el-descriptions-item>
            <el-descriptions-item label="性别">
              <el-tag :type="currentArchive.gender === 1 ? 'primary' : 'danger'" size="small">
                {{ currentArchive.gender === 1 ? '男' : '女' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="出生日期">{{ currentArchive.birthDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ currentArchive.idCard ? maskIdCard(currentArchive.idCard) : '-' }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ currentArchive.phone }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ currentArchive.email || '-' }}</el-descriptions-item>
            <el-descriptions-item label="婚姻状况">{{ getMaritalText(currentArchive.maritalStatus) }}</el-descriptions-item>
            <el-descriptions-item label="民族">{{ currentArchive.nation || '汉族' }}</el-descriptions-item>
            <el-descriptions-item label="政治面貌">{{ getPoliticalText(currentArchive.politicalStatus) }}</el-descriptions-item>
            <el-descriptions-item label="户籍地" :span="2">{{ currentArchive.nativePlace || '-' }}</el-descriptions-item>
            <el-descriptions-item label="现住址" :span="2">{{ currentArchive.address || '-' }}</el-descriptions-item>
            <el-descriptions-item label="紧急联系人">{{ currentArchive.emergencyContact || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ currentArchive.emergencyPhone || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        
        <el-tab-pane label="工作信息" name="work">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="所属部门">{{ currentArchive.deptName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="岗位">{{ currentArchive.positionName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="职级">{{ getLevelText(currentArchive.level) }}</el-descriptions-item>
            <el-descriptions-item label="员工类型">{{ getEmployeeTypeText(currentArchive.employeeType) }}</el-descriptions-item>
            <el-descriptions-item label="入职日期">{{ currentArchive.entryDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="试用期">{{ currentArchive.probationMonths || 0 }}个月</el-descriptions-item>
            <el-descriptions-item label="转正日期">{{ currentArchive.regularDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="currentArchive.status === 1 ? 'success' : 'danger'" size="small">
                {{ currentArchive.status === 1 ? '在职' : '离职' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item v-if="currentArchive.status === 0" label="离职日期">{{ currentArchive.resignDate || '-' }}</el-descriptions-item>
            <el-descriptions-item v-if="currentArchive.status === 0" label="离职原因">{{ getResignReasonText(currentArchive.resignReason) }}</el-descriptions-item>
            <el-descriptions-item label="司龄">
              <el-tag type="info" size="small">{{ currentArchive.workAge || 0 }}年</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(currentArchive.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
        
        <el-tab-pane label="教育背景" name="education">
          <el-table :data="currentArchive.educationList || []" style="width: 100%" v-if="(currentArchive.educationList?.length) > 0">
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="school" label="学校" />
            <el-table-column prop="major" label="专业" width="150" />
            <el-table-column prop="education" label="学历" width="100">
              <template #default="{ row }">
                {{ getEducationText(row.education) }}
              </template>
            </el-table-column>
            <el-table-column prop="degree" label="学位" width="100">
              <template #default="{ row }">
                {{ getDegreeText(row.degree) }}
              </template>
            </el-table-column>
            <el-table-column prop="startDate" label="开始日期" width="120" />
            <el-table-column prop="endDate" label="结束日期" width="120" />
          </el-table>
          <el-empty v-else description="暂无教育背景" :image-size="80" />
        </el-tab-pane>
        
        <el-tab-pane label="工作经历" name="experience">
          <el-table :data="currentArchive.experienceList || []" style="width: 100%" v-if="(currentArchive.experienceList?.length) > 0">
            <el-table-column type="index" label="序号" width="60" />
            <el-table-column prop="company" label="公司" />
            <el-table-column prop="position" label="职位" width="150" />
            <el-table-column prop="startDate" label="开始日期" width="120" />
            <el-table-column prop="endDate" label="结束日期" width="120" />
            <el-table-column prop="description" label="工作描述" min-width="200" />
          </el-table>
          <el-empty v-else description="暂无工作经历" :image-size="80" />
        </el-tab-pane>
      </el-tabs>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="contractVisible" title="合同管理" width="700px">
      <div class="contract-header">
        <span class="contract-title">员工：{{ currentArchive.name }}</span>
        <el-button type="primary" size="small" @click="showAddContract">
          <el-icon><Plus /></el-icon>
          新增合同
        </el-button>
      </div>
      
      <el-table :data="contractList" style="width: 100%; margin-top: 16px;">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="contractNo" label="合同编号" width="150" />
        <el-table-column prop="type" label="合同类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getContractType(row.type)" size="small">
              {{ getContractTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column prop="term" label="合同期限" width="100">
          <template #default="{ row }">
            {{ row.term || '-' }}年
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getContractStatusType(row.status)" size="small">
              {{ getContractStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="viewContract(row)">
              查看
            </el-button>
            <el-button type="primary" link size="small" @click="renewContract(row)">
              续签
            </el-button>
            <el-button type="danger" link size="small" @click="deleteContract(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <el-button @click="contractVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const contractVisible = ref(false)
const isEdit = ref(false)
const archiveRef = ref(null)
const activeTab = ref('basic')
const detailTab = ref('basic')
const currentArchive = ref({})
const contractList = ref([])

const searchForm = reactive({
  name: '',
  employeeNo: '',
  deptId: null,
  status: null
})

const archiveList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const deptList = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '产品部' },
  { id: 3, name: '市场部' },
  { id: 4, name: '人事部' },
  { id: 5, name: '财务部' }
])

const positionList = ref([
  { id: 1, name: '高级工程师' },
  { id: 2, name: '中级工程师' },
  { id: 3, name: '初级工程师' },
  { id: 4, name: '产品经理' },
  { id: 5, name: '人事专员' }
])

const archiveForm = reactive({
  id: null,
  employeeNo: '',
  name: '',
  gender: 1,
  idCard: '',
  birthDate: '',
  phone: '',
  email: '',
  maritalStatus: 1,
  nation: '汉族',
  politicalStatus: 4,
  nativePlace: '',
  address: '',
  emergencyContact: '',
  emergencyPhone: '',
  deptId: null,
  positionId: null,
  level: 2,
  employeeType: 1,
  entryDate: '',
  probationMonths: 3,
  regularDate: '',
  status: 1,
  resignDate: '',
  resignReason: null,
  workAge: 0,
  educationList: [],
  experienceList: [],
  createTime: ''
})

const archiveRules = {
  employeeNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑档案' : '新增档案')

const maskIdCard = (idCard) => {
  if (!idCard) return ''
  return idCard.replace(/(\d{6})\d{8}(\d{4})/, '$1********$2')
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const getMaritalText = (status) => {
  const texts = { 1: '未婚', 2: '已婚', 3: '离异', 4: '丧偶' }
  return texts[status] || '-'
}

const getPoliticalText = (status) => {
  const texts = { 1: '中共党员', 2: '中共预备党员', 3: '共青团员', 4: '群众', 5: '其他' }
  return texts[status] || '-'
}

const getEducationText = (education) => {
  const texts = { 1: '高中及以下', 2: '大专', 3: '本科', 4: '硕士', 5: '博士' }
  return texts[education] || '-'
}

const getDegreeText = (degree) => {
  const texts = { 1: '学士', 2: '硕士', 3: '博士', 4: '无' }
  return texts[degree] || '-'
}

const getLevelText = (level) => {
  const texts = { 1: 'P1-初级', 2: 'P2-中级', 3: 'P3-高级', 4: 'P4-资深', 5: 'P5-专家' }
  return texts[level] || '-'
}

const getEmployeeTypeText = (type) => {
  const texts = { 1: '全职', 2: '兼职', 3: '实习', 4: '外包' }
  return texts[type] || '-'
}

const getResignReasonText = (reason) => {
  const texts = { 1: '个人原因', 2: '薪资原因', 3: '发展原因', 4: '家庭原因', 5: '其他' }
  return texts[reason] || '-'
}

const getContractType = (type) => {
  const types = { 1: 'primary', 2: 'success', 3: 'warning' }
  return types[type] || 'info'
}

const getContractTypeText = (type) => {
  const texts = { 1: '固定期限', 2: '无固定期限', 3: '试用期' }
  return texts[type] || '-'
}

const getContractStatusType = (status) => {
  const types = { 1: 'success', 2: 'warning', 3: 'info' }
  return types[status] || 'danger'
}

const getContractStatusText = (status) => {
  const texts = { 1: '履行中', 2: '即将到期', 3: '已到期' }
  return texts[status] || '-'
}

const loadList = () => {
  loading.value = true
  
  setTimeout(() => {
    const mockData = [
      {
        id: 1,
        employeeNo: 'EMP001',
        name: '张三',
        avatar: '',
        gender: 1,
        idCard: '110101199001011234',
        phone: '13800138001',
        email: 'zhangsan@company.com',
        deptName: '技术部',
        deptId: 1,
        positionName: '高级工程师',
        positionId: 1,
        entryDate: '2020-03-15',
        workAge: 5,
        status: 1,
        createTime: '2020-03-15 10:00:00',
        birthDate: '1990-01-01',
        maritalStatus: 2,
        nation: '汉族',
        politicalStatus: 1,
        nativePlace: '北京市',
        address: '北京市朝阳区xxx小区',
        emergencyContact: '张三父亲',
        emergencyPhone: '13900139001',
        level: 3,
        employeeType: 1,
        probationMonths: 3,
        regularDate: '2020-06-15',
        educationList: [
          {
            school: '北京大学',
            major: '计算机科学与技术',
            education: 3,
            degree: 1,
            startDate: '2009-09-01',
            endDate: '2013-06-30'
          },
          {
            school: '清华大学',
            major: '软件工程',
            education: 4,
            degree: 2,
            startDate: '2013-09-01',
            endDate: '2016-06-30'
          }
        ],
        experienceList: [
          {
            company: '阿里巴巴',
            position: '高级开发工程师',
            startDate: '2016-07-01',
            endDate: '2020-02-28',
            description: '负责电商平台核心模块的开发与维护'
          }
        ]
      },
      {
        id: 2,
        employeeNo: 'EMP002',
        name: '李四',
        avatar: '',
        gender: 1,
        idCard: '110101199202022345',
        phone: '13800138002',
        email: 'lisi@company.com',
        deptName: '技术部',
        deptId: 1,
        positionName: '中级工程师',
        positionId: 2,
        entryDate: '2021-06-20',
        workAge: 4,
        status: 1,
        createTime: '2021-06-20 10:00:00',
        birthDate: '1992-02-02',
        maritalStatus: 1,
        nation: '汉族',
        politicalStatus: 3,
        nativePlace: '北京市',
        address: '北京市海淀区xxx小区',
        emergencyContact: '李四母亲',
        emergencyPhone: '13900139002',
        level: 2,
        employeeType: 1,
        probationMonths: 3,
        regularDate: '2021-09-20',
        educationList: [
          {
            school: '北京理工大学',
            major: '软件工程',
            education: 3,
            degree: 1,
            startDate: '2010-09-01',
            endDate: '2014-06-30'
          }
        ],
        experienceList: [
          {
            company: '字节跳动',
            position: '开发工程师',
            startDate: '2014-07-01',
            endDate: '2021-05-31',
            description: '参与短视频平台的后端开发'
          }
        ]
      },
      {
        id: 3,
        employeeNo: 'EMP003',
        name: '王五',
        avatar: '',
        gender: 2,
        idCard: '110101198803033456',
        phone: '13800138003',
        email: 'wangwu@company.com',
        deptName: '产品部',
        deptId: 2,
        positionName: '产品经理',
        positionId: 4,
        entryDate: '2019-09-10',
        workAge: 6,
        status: 1,
        createTime: '2019-09-10 10:00:00',
        birthDate: '1988-03-03',
        maritalStatus: 2,
        nation: '汉族',
        politicalStatus: 1,
        nativePlace: '上海市',
        address: '上海市浦东新区xxx小区',
        emergencyContact: '王五丈夫',
        emergencyPhone: '13900139003',
        level: 4,
        employeeType: 1,
        probationMonths: 3,
        regularDate: '2019-12-10',
        educationList: [
          {
            school: '复旦大学',
            major: '市场营销',
            education: 3,
            degree: 1,
            startDate: '2006-09-01',
            endDate: '2010-06-30'
          }
        ],
        experienceList: [
          {
            company: '美团',
            position: '产品经理',
            startDate: '2010-07-01',
            endDate: '2019-08-31',
            description: '负责外卖平台产品规划'
          }
        ]
      }
    ]
    
    archiveList.value = mockData
    pagination.total = mockData.length
    loading.value = false
  }, 500)
}

const resetForm = () => {
  searchForm.name = ''
  searchForm.employeeNo = ''
  searchForm.deptId = null
  searchForm.status = null
  loadList()
}

const showAddDialog = () => {
  isEdit.value = false
  activeTab.value = 'basic'
  Object.assign(archiveForm, {
    id: null,
    employeeNo: '',
    name: '',
    gender: 1,
    idCard: '',
    birthDate: '',
    phone: '',
    email: '',
    maritalStatus: 1,
    nation: '汉族',
    politicalStatus: 4,
    nativePlace: '',
    address: '',
    emergencyContact: '',
    emergencyPhone: '',
    deptId: null,
    positionId: null,
    level: 2,
    employeeType: 1,
    entryDate: '',
    probationMonths: 3,
    regularDate: '',
    status: 1,
    resignDate: '',
    resignReason: null,
    workAge: 0,
    educationList: [],
    experienceList: [],
    createTime: ''
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  currentArchive.value = { ...row }
  detailTab.value = 'basic'
  detailVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  activeTab.value = 'basic'
  Object.assign(archiveForm, { ...row })
  dialogVisible.value = true
}

const handleContract = (row) => {
  currentArchive.value = { ...row }
  
  contractList.value = [
    {
      id: 1,
      contractNo: 'HT2023001',
      type: 1,
      startDate: '2023-01-01',
      endDate: '2026-12-31',
      term: 3,
      status: 1
    },
    {
      id: 2,
      contractNo: 'HT2020001',
      type: 1,
      startDate: '2020-01-01',
      endDate: '2022-12-31',
      term: 3,
      status: 3
    }
  ]
  
  contractVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除员工"${row.name}"的档案吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = archiveList.value.findIndex(a => a.id === row.id)
    if (index > -1) {
      archiveList.value.splice(index, 1)
      pagination.total--
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleImport = () => {
  ElMessage.info('导入功能')
}

const handleExport = () => {
  ElMessage.info('导出功能')
}

const addEducation = () => {
  archiveForm.educationList.push({
    school: '',
    major: '',
    education: 3,
    degree: 4,
    startDate: '',
    endDate: ''
  })
}

const removeEducation = (index) => {
  archiveForm.educationList.splice(index, 1)
}

const addExperience = () => {
  archiveForm.experienceList.push({
    company: '',
    position: '',
    startDate: '',
    endDate: '',
    description: ''
  })
}

const removeExperience = (index) => {
  archiveForm.experienceList.splice(index, 1)
}

const showAddContract = () => {
  ElMessage.info('新增合同功能')
}

const viewContract = (row) => {
  ElMessage.info('查看合同功能')
}

const renewContract = (row) => {
  ElMessage.info('续签合同功能')
}

const deleteContract = (row) => {
  ElMessageBox.confirm('确定要删除该合同吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = contractList.value.findIndex(c => c.id === row.id)
    if (index > -1) {
      contractList.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const submitForm = async () => {
  await archiveRef.value.validate()
  
  if (isEdit.value) {
    ElMessage.success('修改成功')
  } else {
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
  loadList()
}

onMounted(() => {
  loadList()
})
</script>

<style lang="scss" scoped>
.archive-container {
  .search-card {
    .card-header {
      font-weight: bold;
    }
  }
  
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
      
      .header-actions {
        display: flex;
        gap: 10px;
      }
    }
    
    .contract-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .contract-title {
        font-size: 15px;
        font-weight: 500;
      }
    }
  }
}
</style>
