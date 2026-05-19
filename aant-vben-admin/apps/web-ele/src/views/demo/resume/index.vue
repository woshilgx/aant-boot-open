<template>
    <Page auto-content-height>
        <el-card shadow="never">
            <aa-panel :maxHeight="'220px'" :minHeight="'60px'" button-size="small">
                <template #default>
                    <el-form :model="queryParams" ref="queryForm" :inline="true">
                            <el-form-item label="姓名" prop="name">
                                <el-input
                                        v-model="queryParams.name"
                                        placeholder="请输入姓名"
                                        clearable
                                        style="width: 240px"
                                        @keyup.enter="handleQuery"
                                />
                            </el-form-item>
                            <el-form-item label="性别" prop="sex">
                                <aa-dict-select v-model="queryParams.sex" dictType="sys_user_sex" placeholder="请选择性别"
                                                :selectStyle="{ width: '240px' }"></aa-dict-select>
                            </el-form-item>
                    </el-form>
                </template>

                <!-- 查询按钮放入 btn 插槽 -->
                <template #btn>
                    <el-button type="primary" :icon="Search" @click="handleQuery">
                        查询
                    </el-button>
                    <el-button :icon="ElRefresh" @click="resetQuery">重置</el-button>
                </template>
            </aa-panel>

            <!-- 工具栏  -->
            <vxe-toolbar ref="toolbarRef" custom>
                <template #buttons>
                    <el-row :gutter="10" class="mb8">
                        <el-col :span="1.5">
                            <el-button type="primary" :icon="Plus" plain
                                       @click="handleAdd" v-access:code="['resume:resume:add']">
                                新增
                            </el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="success" :icon="Edit" plain
                                       :disabled="single" @click="handleUpdate" v-access:code="['resume:resume:edit']">
                                修改
                            </el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="danger" :icon="Delete" plain :disabled="multiple"
                                       @click="handleDelete" v-access:code="['resume:resume:remove']">
                                删除
                            </el-button>
                        </el-col>
                        <el-col :span="1.5">
                            <el-button type="warning" :icon="Download" plain
                                       @click="handleExport" v-access:code="['resume:resume:export']">
                                导出
                            </el-button>
                        </el-col>
                    </el-row>
                </template>
            </vxe-toolbar>

            <div class="table-wrapper">
                <vxe-table
                        ref="resumeTable"
                        border
                        round
                        show-overflow
                        size="medium"
                        auto-resize
                        :min-height="`${tableHeight}px`"
                        :max-height="`${tableHeight}px`"
                        :loading="loading"
                        :row-config="rowConfig"
                        :column-config="columnConfig"
                        :data="resumeList"
                        :sort-config="{trigger: 'cell',orders: ['desc', 'asc', null],remote:true}"
                        @checkbox-all="selectAllEvent"
                        @checkbox-change="handleSelectionChange"
                        @cell-click="cellClickEvent"
                        @sort-change="sortChangeEvent">
                    <vxe-column type="checkbox" width="40" />
                    <vxe-column type="seq" title="序号" width="60" />
                            <!-- <vxe-column title="唯一标识" field="id" sortable/> -->
                            <vxe-column field="profilePhoto" title="头像" sortable />
                            <vxe-column field="name" title="姓名" sortable />
                            <vxe-column field="sex" title="性别" sortable>
                                <template #default="{ row }">
                                    <aa-dict-view :value="row.sex" dictType="sys_user_sex"></aa-dict-view>
                                </template>
                            </vxe-column>
                            <vxe-column field="nation" title="民族" sortable />
                            <vxe-column field="addressCode" title="现在区域" sortable />
                            <vxe-column field="detailAddress" title="详细地址" sortable />
                            <vxe-column field="mapPoint" title="所在位置" sortable />
                            <vxe-column field="leaveTime" title="离职时间" sortable />
                            <vxe-column field="salary" title="期待薪水" sortable />
                            <vxe-column field="skill" title="技能" sortable />
                            <vxe-column field="synopsis" title="个人简介" sortable />
                            <vxe-column field="production" title="作品" sortable />
                            <vxe-column field="remark" title="备注" sortable />
                    <vxe-column title="操作" align="center" width="200" fixed="right">
                        <template #default="{ row }">
                            <el-button
                                    size="small"
                                    type="info"
                                    plain
                                    @click="handleView(row)"
                                    v-access:code="['resume:resume:view']"
                            >查看</el-button>
                            <el-button
                                    size="small"
                                    type="success"
                                    plain
                                    @click="handleUpdate(row)"
                                    v-access:code="['resume:resume:edit']"
                            >修改</el-button>
                            <el-button
                                    size="small"
                                    type="danger"
                                    plain
                                    @click="handleDelete(row)"
                                    v-access:code="['resume:resume:remove']"
                            >删除</el-button>
                        </template>
                    </vxe-column>
                </vxe-table>

                <vxe-pager
                        border
                        size="medium"
                        :loading="loading"
                        :current-page="queryParams.pageNum"
                        :page-size="queryParams.pageSize"
                        :total="total"
                        :layouts="['PrevPage', 'JumpNumber', 'NextPage', 'FullJump', 'Sizes', 'Total']"
                        @page-change="handlePageChange">
                </vxe-pager>
            </div>
        </el-card>

        <!-- 新增/修改个人简历管理对话框 -->
        <vxe-drawer :title="title" v-model="open" :width="drawerWidth" :loading="openLoading" @hide="cancel" resize show-footer esc-closable>
            <template #default>
                <el-form ref="formRef" :model="form" :rules="rules" label-width="160px" :disabled="readonly">
                    <el-row justify="start">
                                <el-col :span="12">
                                    <el-form-item label="头像" prop="profilePhoto">
                                        <el-input clearable v-model="form.profilePhoto" placeholder="请输入头像" maxlength="100" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="姓名" prop="name">
                                        <el-input clearable v-model="form.name" placeholder="请输入姓名" maxlength="64" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="性别" prop="sex">
                                        <aa-dict-radio v-model="form.sex" dictType="sys_user_sex"></aa-dict-radio>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="民族" prop="nation">
                                        <el-input clearable v-model="form.nation" placeholder="请输入民族" maxlength="10" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="现在区域" prop="addressCode">
                                        <el-input clearable v-model="form.addressCode" placeholder="请输入现在区域" maxlength="64" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="详细地址" prop="detailAddress">
                                        <el-input clearable v-model="form.detailAddress" placeholder="请输入详细地址" maxlength="64" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="24">
                                    <el-form-item label="所在位置" prop="mapPoint">
                                        <el-input v-model="form.mapPoint" type="textarea" show-word-limit maxlength="255" placeholder="请输入内容" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="离职时间" prop="leaveTime">
                                        <el-date-picker clearable style="width: 100%"
                                                        v-model="form.leaveTime"
                                                        type="date"
                                                        value-format="YYYY-MM-DD"
                                                        placeholder="选择离职时间">
                                        </el-date-picker>
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="期待薪水" prop="salary">
                                        <el-input clearable v-model="form.salary" placeholder="请输入期待薪水" maxlength="-1" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="技能" prop="skill">
                                        <el-input clearable v-model="form.skill" placeholder="请输入技能" maxlength="200" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="12">
                                    <el-form-item label="个人简介" prop="synopsis">
                                        <el-input clearable v-model="form.synopsis" placeholder="请输入个人简介" maxlength="$column.columnLength" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="24">
                                    <el-form-item label="作品" prop="production">
                                        <el-input v-model="form.production" type="textarea" show-word-limit maxlength="2000" placeholder="请输入内容" />
                                    </el-form-item>
                                </el-col>
                                <el-col :span="24">
                                    <el-form-item label="备注" prop="remark">
                                        <el-input v-model="form.remark" type="textarea" show-word-limit maxlength="225" placeholder="请输入内容" />
                                    </el-form-item>
                                </el-col>
                    </el-row>
                </el-form>
            </template>
            <template #footer>
                <div class="footer-buttons-center">
                    <el-button v-if="!readonly" type="primary" @click="submitForm" :loading="openLoading">保 存</el-button>
                    <el-button @click="cancel">{{readonly?'关 闭':'取 消'}}</el-button>
                </div>
            </template>
        </vxe-drawer>
    </Page>
</template>

<script setup lang="ts">
    import { ref, reactive, onMounted, nextTick } from 'vue'
    import { ElForm, ElMessage, ElMessageBox } from 'element-plus'
    import { Page, useVbenDrawer } from '@vben/common-ui';
    import { Search, Refresh as ElRefresh, Plus, Edit, Delete, Download } from '@element-plus/icons-vue';

    import type { VxeTableInstance, VxeTablePropTypes, VxeToolbarInstance, VxeTableEvents } from 'vxe-table';

    // 工具函数
    import { DownloadUtil } from '#/utils/downloadUtil'
    // 使用动态高度 Hook
    import { dynamicTableHeight } from '#/utils/dynamicTableHeight';
    const tableHeight = dynamicTableHeight();
    // 使用响应式 drawer 宽度
    import { useResponsiveDrawer } from '#/utils/drawerResponsive'
    const { drawerWidth } = useResponsiveDrawer('800px')

    // 导入API
    import {
        pageResume,
        getResume,
        delResume,
        addResume,
        updateResume,
        exportResume
    } from '#/api/demo/resume/index';

    import { DemoResumeApiModel } from '#/api/demo/resume/index';

    // 状态管理
    const loading = ref(true)
    const open = ref(false)
    const openLoading = ref(false)
    const readonly = ref(false)
    const total = ref(0)
    const resumeList = ref<DemoResumeApiModel.DemoResume[]>([])
    const ids = ref<string[]>([])
    const multiple = ref(true)
    const single = ref(true)

    // 表单引用
    const formRef = ref<InstanceType<typeof ElForm>>()
    const queryForm = ref<InstanceType<typeof ElForm>>()

    // 表单初始化
    const INIT_FORM_DATA = DemoResumeApiModel.createResume();
    const form = reactive<DemoResumeApiModel.DemoResume>({ ...INIT_FORM_DATA });

    // 查询参数初始化
    const INIT_QUERY_PARAMS = DemoResumeApiModel.createResumeQuery();
    const queryParams = reactive<DemoResumeApiModel.DemoResumeQuery>({ ...INIT_QUERY_PARAMS });

    // 表单验证规则
    const rules = reactive({
    })

    // 标题
    const title = ref('')

    // 表单重置
    const reset = () => {
        // 获取新的初始数据
        const newFormData = DemoResumeApiModel.createResume();
        // 清空现有表单数据
        Object.keys(form).forEach(key => {
            delete form[key];
        });
        // 设置新的表单数据
        Object.assign(form, newFormData);
        // 重置表单验证
        if (formRef.value) {
            nextTick(() => {
                formRef.value?.clearValidate();
            });
        }
    }

    // 重置按钮操作
    const resetQuery = () => {
        Object.assign(queryParams, INIT_QUERY_PARAMS);
        if (queryForm.value) {
            queryForm.value.resetFields()
        }
        handleQuery()
    }

    ////////////////////////////////////////table///开始///////////////////////////////////////

    const resumeTable = ref<VxeTableInstance>(); // 初始化表格引用
    const toolbarRef = ref<VxeToolbarInstance>()

    // 完善 rowConfig 的类型声明
    const rowConfig = reactive<VxeTablePropTypes.RowConfig>({
        isHover: true,
        keyField: 'id', // 推荐添加唯一键字段
        isCurrent: true,   // 可选：启用当前行高亮
        isChecked: true    // 可选：启用复选框
    })

    const columnConfig = reactive<VxeTablePropTypes.ColumnConfig>({
        resizable: true
    })

    // 全选事件
    const selectAllEvent = () => {
        getSelectEvent();
    };

    // 多选框选中数据
    const handleSelectionChange = () => {
        getSelectEvent();
    };

    // 获取选择的行
    const getSelectEvent = () => {
        if (!resumeTable.value) return [];

        const selectRecords = resumeTable.value.getCheckboxRecords();
        ids.value = selectRecords.map(item => item.id);
        single.value = selectRecords.length !== 1;
        multiple.value = !selectRecords.length;
        return selectRecords;
    };

    // 分页控件触发事件
    const handlePageChange = ({ currentPage, pageSize }: { currentPage: number; pageSize: number }) => {
        queryParams.pageNum = currentPage;
        queryParams.pageSize = pageSize;
        getList();
    };

    const cellClickEvent: VxeTableEvents.CellClick<DemoResumeApiModel.DemoResume> = ({ row, column }) => {
        // 可以添加单元格点击处理逻辑
    }

    // 排序事件
    const sortChangeEvent = ({ property, order }: { property: string; order: 'asc' | 'desc' | null }) => {
        queryParams.orderByColumn = property;
        queryParams.isAscDesc = order === 'asc' ? 'asc' : 'desc';
        getList();
    };

    ////////////////////////////////////////table////结束//////////////////////////////////////

    // 查询列表
    const getList = async () => {
        loading.value = true
        try {
            const params = { ...queryParams }
            const response = await pageResume(params)
                resumeList.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            console.error('获取列表失败:', error)
            ElMessage.error('获取列表失败')
        } finally {
            loading.value = false
        }
    }

    // 取消按钮
    const cancel = () => {
        open.value = false
        reset()
    }

    // 搜索按钮操作
    const handleQuery = () => {
        queryParams.pageNum = 1
        getList()
    }

    // 新增按钮操作
    const handleAdd = () => {
        reset()
        readonly.value = false
        open.value = true
        title.value = '添加个人简历管理'
    }

    // 查看按钮操作
    const handleView = async (row: DemoResumeApiModel.DemoResume) => {
        reset()
        readonly.value = true
        open.value = true
        openLoading.value = true
        title.value = '查看个人简历管理'

        const id = row.id
                try {
            const response = await getResume(id)
            Object.assign(form, response.data)
        } catch (error) {
            console.error('获取详情失败:', error)
            ElMessage.error('获取详情失败')
        } finally {
            openLoading.value = false
        }
    }

    // 修改按钮操作
    const handleUpdate = async (row: DemoResumeApiModel.DemoResume) => {
        reset()
        readonly.value = false
        open.value = true
        title.value = '修改个人简历管理'
        openLoading.value = true

        const id = row.id || ids.value[0]
        try {
            const response = await getResume(id)
            Object.assign(form, response.data)
        } catch (error) {
            console.error('获取详情失败:', error)
            ElMessage.error('获取详情失败')
        } finally {
            openLoading.value = false
        }
    }

    // 提交表单
    const submitForm = async () => {
        if (!formRef.value) return

        const valid = await formRef.value.validate()
        if (!valid) return

        openLoading.value = true
        try {
            if (form.id) {
                await updateResume(form)
                ElMessage.success('修改成功')
            } else {
                await addResume(form)
                ElMessage.success('新增成功')
            }

            open.value = false
            getList()
        } catch (error) {
            console.error('提交表单失败:', error)
        } finally {
            openLoading.value = false
        }
    }

    // 删除按钮操作
    const handleDelete = async (row?: DemoResumeApiModel.DemoResume) => {
        const del_ids = row?.id ? [row.id] : (ids.value || []);
        try {
            await ElMessageBox.confirm('是否确认删除选中的数据?', '警告', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            })

            await delResume(del_ids)
            ElMessage.success('删除成功')
            getList()

            multiple.value = true
            single.value = true
        } catch (error) {
            console.error('导出失败:', error)
        }
    }

    // 导出按钮操作
    const handleExport = async () => {
      try {
        openLoading.value = true;
        const response = await exportResume(queryParams)

        // 使用 DownloadUtil 处理导出
        const filename = `个人简历管理数据_${new Date().getTime()}`;
        await DownloadUtil.downloadExcelResponse(response, filename);

        ElMessage.success('导出成功');
      } catch (error) {
        console.error('导出失败:', error);
        ElMessage.error(error.message || '导出失败');
      } finally {
        openLoading.value = false;
      }
    }

    // 初始化
    onMounted(() => {
        getList()

        const $thisTable = resumeTable.value
        const $toolbar = toolbarRef.value
        if ($thisTable && $toolbar) {
            $thisTable.connect($toolbar)
        }
    })
</script>

<style scoped>
    .el-button-group {
        margin-left: 10px;
    }
</style>