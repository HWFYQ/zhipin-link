<template>
  <div class="editor-wrapper">
    <Toolbar 
      class="editor-toolbar" 
      :editor="editorRef" 
      :defaultConfig="toolbarConfig" 
      mode="default" 
    />
    <Editor 
      class="editor-container" 
      v-model="valueHtml" 
      :defaultConfig="editorConfig" 
      mode="default" 
      @onCreated="handleCreated"
      @onChange="handleChange" 
    />
  </div>
</template>

<script setup>
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { ref, shallowRef, onBeforeUnmount, watch } from 'vue'

const emit = defineEmits(['update:modelValue'])
const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  placeholder: {
    type: String,
    default: '请输入内容...'
  },
  height: {
    type: String,
    default: '400px'
  }
})

const valueHtml = ref(props.modelValue)
const editorRef = shallowRef()

watch(() => props.modelValue, (newVal) => {
  if (newVal !== valueHtml.value) {
    valueHtml.value = newVal
  }
})

const toolbarConfig = {
  excludeKeys: [
    'group-video'
  ]
}

const editorConfig = { 
  placeholder: props.placeholder,
  readOnly: false,
  MENU_CONF: {}
}

editorConfig.MENU_CONF['uploadImage'] = {
  base64LimitSize: 1024 * 1024 * 5
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor == null) return
  editor.destroy()
})

const handleCreated = (editor) => {
  editorRef.value = editor
}

const handleChange = (editor) => {
  emit('update:modelValue', editor.getHtml())
}
</script>

<style scoped>
.editor-wrapper {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  overflow: hidden;
}

.editor-toolbar {
  border-bottom: 1px solid #e8e8e8;
  background: #fafafa;
}

.editor-container {
  height: v-bind(height);
  overflow-y: auto;
}

.editor-container :deep(.w-e-text-container) {
  background: #fff;
}

.editor-container :deep(.w-e-text-placeholder) {
  color: #999;
}
</style>

