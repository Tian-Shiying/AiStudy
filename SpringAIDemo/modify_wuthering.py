path = r'D:\Program Files\workspace\AiStudy\SpringAIDemo\src\main\resources\static\wuthering-assistant.html'
with open(path, 'r', encoding='utf-8') as f:
    text = f.read()

# 1. 插入工具函数到 script 顶部（常量定义之后，Tab 切换之前）
util_block = r'''        // ==================== 跨助手用户系统工具函数 ====================
        function getDeviceId() { let id = localStorage.getItem('game_assistant_device_id'); if (!id) { id = 'dev_' + Math.random().toString(36).substring(2,15) + Date.now().toString(36); localStorage.setItem('game_assistant_device_id', id); } return id; }
        async function saveFavorite(type, title, content, sourceGame, relatedName) { const item = { deviceId: getDeviceId(), type, title, content, sourceGame, relatedName: relatedName||'', createTime: Date.now() }; try { await fetch('/user/favorites', { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(item) }); } catch(e){ console.warn('同步收藏失败',e); } }
        async function saveChatHistory(game, question, answer) { const item = { deviceId: getDeviceId(), game, question, answer, timestamp: Date.now() }; try { await fetch('/user/history', { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(item) }); } catch(e){ console.warn('同步历史失败',e); } }
        function escapeJs(str){ if(!str) return ''; return String(str).replace(/\\/g,'\\\\').replace(/'/g,"\'").replace(/\n/g,'\n').replace(/\r/g,'\r'); }

'''
marker = '        // ==================== Tab 切换 ====================\n'
if marker in text and 'function getDeviceId()' not in text.split(marker)[0]:
    text = text.replace(marker, util_block + marker)

# 2. 配队推荐使用 JSON.stringify(r)
text = text.replace(
    "saveFavorite('team','鸣潮配队：${escapeJs(r.name)}','${escapeJs(formatTeamContent(r))}','wuthering','')",
    "saveFavorite('team','鸣潮配队：${escapeJs(r.name)}','${escapeJs(JSON.stringify(r))}','wuthering','')"
)

# 3. 装备推荐使用 JSON.stringify(r)
text = text.replace(
    "saveFavorite('equipment','鸣潮装备推荐：${escapeJs(target.name)}','${escapeJs(formatEquipContent(r))}','wuthering','${escapeJs(target.name)}')",
    "saveFavorite('equipment','鸣潮装备推荐：${escapeJs(target.name)}','${escapeJs(JSON.stringify(r))}','wuthering','${escapeJs(target.name)}')"
)

# 4. 删除旧的工具函数（saveFavorite / saveChatHistory / getDeviceId）
old_util = '''        async function saveFavorite(type, title, content, sourceGame, relatedName) {
            const deviceId = getDeviceId();
            try {
                const res = await fetch(`${API_BASE.replace('/wuthering','')}/user/favorites`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ deviceId, type, title, content, sourceGame, relatedName })
                });
                const data = await res.json();
                if (data.success) showToast('已收藏到用户中心');
                else showToast('收藏失败：' + (data.error || '未知错误'));
            } catch (e) { showToast('收藏失败'); }
        }

        async function saveChatHistory(game, question, answer) {
            const deviceId = getDeviceId();
            try {
                await fetch(`${API_BASE.replace('/wuthering','')}/user/history`, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ deviceId, game, question, answer })
                });
            } catch (e) { console.warn('保存问答历史失败', e); }
        }

        function getDeviceId() {
            let id = localStorage.getItem('game_assistant_device_id');
            if (!id) {
                id = 'dev_' + Math.random().toString(36).substring(2, 15) + Date.now().toString(36);
                localStorage.setItem('game_assistant_device_id', id);
            }
            return id;
        }

'''
text = text.replace(old_util, '')

# 5. 删除旧的 escapeJs
old_escapejs = r'''        function escapeJs(text) {
            return text.replace(/\\\\/g, '\\\\\\\\\\\\\\\\').replace(/'/g, "\\\\\\\\'").replace(/\n/g, '\\\\\\\\n').replace(/\r/g, '').replace(/"/g, '\\\\\\\\"');
        }

'''
text = text.replace(old_escapejs, '')

with open(path, 'w', encoding='utf-8') as f:
    f.write(text)

print('done')
