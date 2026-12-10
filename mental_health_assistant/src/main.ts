import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import ElementPlusComponents from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIcons from '@element-plus/icons-vue'
import router from './router'
import {createPinia} from "pinia";

const app = createApp(App)
app.use(ElementPlusComponents).use(router).use(createPinia())

for (const [key, component] of Object.entries(ElementPlusIcons)) {
    app.component(key, component)
}

app.mount('#app')
