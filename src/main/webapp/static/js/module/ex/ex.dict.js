
var szEx = {

    statusText: function (code) {
        var map = {
            'WAIT_ASSIGN': '待分配',
            'WAIT_ACCEPT': '待接收',
            'PROCESSING': '处理中',
            'WAIT_SUPPLEMENT': '待补充',
            'ANSWERED': '已答复',
            'CLOSED': '已关闭'
        };
        return map[code] || (code || '-');
    },

    statusColor: function (code) {
        var map = {
            'WAIT_ASSIGN': '#83501e',
            'WAIT_ACCEPT': '#83501e',
            'PROCESSING': '#285981',
            'WAIT_SUPPLEMENT': '#963e38',
            'ANSWERED': '#246348',
            'CLOSED': '#43534e'
        };
        return map[code] || '#43534e';
    },

    sourceText: function (code) {
        var map = {
            'CHAT': '问答转接',
            'IDENTIFY': '识图求证',
            'AUDIO': '音频求证',
            'COMMON': '直接提问'
        };
        return map[code] || (code || '-');
    },

    replyTypeText: function (code) {
        return code === 'SUPPLEMENT_REQUEST' ? '要求补充' : '正式答复';
    },

    profileStatusText: function (code) {
        var map = {'PENDING': '待审核', 'APPROVED': '已通过', 'REJECTED': '已驳回'};
        return map[code] || (code || '-');
    },

    verifyResultText: function (code) {
        var map = {'CONFIRM': '确认', 'CORRECT': '更正', 'UNCERTAIN': '存疑'};
        return map[code] || (code || '-');
    },

    targetTypeText: function (code) {
        var map = {'IDENTIFY': '识图结果', 'OBSERVATION': '观察记录'};
        return map[code] || (code || '-');
    },

    badge: function (text, color) {
        return '<span style="display:inline-block;padding:1px 8px;border-radius:10px;'
            + 'font-size:12px;color:#fff;background:' + (color || '#43534e') + '">'
            + (text || '-') + '</span>';
    },

    time: function (ts) {
        if (!ts) {
            return '-';
        }
        if (typeof ts === 'string') {
            return ts.length > 16 ? ts.substring(0, 16) : ts;
        }
        var d = new Date(ts);
        var pad = function (n) { return n < 10 ? '0' + n : '' + n; };
        return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
            + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes());
    }
};
