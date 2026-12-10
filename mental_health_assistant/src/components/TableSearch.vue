<template>
    <el-form
        ref="filterRuleFormRef"
        :model="formData"
    >
        <el-row :gutter="24">
            <el-col
                v-for="item in formItem"
                :key="item.prop"
                :span="8"
            >
                <el-form-item
                    :label="item.label"
                    :prop="item.prop"
                >
                    <component
                        :is="item.component"
                        :placeholder="item.placeholder"
                        v-model="formData[item.prop]"
                    >
                        <template v-if="item.component === 'el-select'">
                            <el-option
                                v-for="option in item.options"
                                :key="option.value"
                                :label="option.label"
                                :value="option.value"
                            ></el-option>
                        </template>
                    </component>
                </el-form-item>
            </el-col>
        </el-row>

        <el-row class="button-group">
            <el-button type="primary" @click="emitSearchEvent">查询</el-button>
            <el-button @click="resetForm">重置</el-button>
        </el-row>
    </el-form>
</template>

<script setup lang="ts">
import {type PropType, reactive, ref} from "vue";
import type {FormInstance} from "element-plus";

interface FormOptions {
    label: string,
    value: string | number
}

interface FormItem {
    prop: string,
    component: string,
    label: string,
    placeholder?: string,
    options?: FormOptions[],
}

defineProps({
    formItem: {
        type: Array as PropType<FormItem[]>,
        required: true,
    }
})

const filterRuleFormRef = ref<FormInstance>();
const formData = reactive<Record<string, string | number>>({});

const emit = defineEmits(["search"])
const emitSearchEvent = ()=>{
    emit("search", formData);
}

const resetForm = () => {
    filterRuleFormRef.value?.resetFields();
}
</script>

<style scoped lang="scss">

</style>