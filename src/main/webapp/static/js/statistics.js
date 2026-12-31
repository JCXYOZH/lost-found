(function () {
  'use strict';
  const root = document.getElementById('statisticsRoot');
  if (!root || !window.echarts) return;
  const ctx = document.body.dataset.contextPath || '';
  let charts = [];
  const fontFamily = '"PingFang SC", "Microsoft YaHei", system-ui, sans-serif';
  const textColor = '#4f676a';
  function palette() { return ['#174c4f', '#e6a43c', '#2f7d80', '#6b5b95', '#c76d45', '#6b8e78', '#8d78b5', '#9b8b72']; }
  function baseChart(id, option) {
    const el = document.getElementById(id); if (!el) return;
    const chart = echarts.init(el);
    chart.setOption(Object.assign({ textStyle: { fontFamily }, backgroundColor: 'transparent', aria: { enabled: true } }, option));
    charts.push(chart);
  }
  const itemTypeLabels = { LOST: '失物', FOUND: '拾物' };
  const itemStatusLabels = { pending: '待审核', published: '已发布', matched: '已匹配', claimed: '认领中', completed: '已完成', rejected: '已驳回', closed: '已关闭' };
  function pie(id, rows, name, labels) {
    baseChart(id, {
      color: palette(),
      tooltip: { trigger: 'item', backgroundColor: 'rgba(18,59,63,.95)', borderWidth: 0, textStyle: { color: '#fff' }, formatter: '{b}<br/>{c} 条（{d}%）' },
      legend: { bottom: 0, type: 'scroll', itemWidth: 10, itemHeight: 10, itemGap: 12, textStyle: { color: textColor, fontSize: 11 } },
      series: [{ name, type: 'pie', radius: ['40%', '60%'], center: ['50%', '44%'], itemStyle: { borderColor: '#fff', borderWidth: 2, borderRadius: 5 }, label: { color: textColor, fontSize: 11, lineHeight: 15, formatter: '{b}\n{d}%', overflow: 'none' }, labelLine: { length: 12, length2: 10, maxSurfaceAngle: 80 }, data: (rows || []).map(x => ({ name: (labels && labels[x.name]) || x.name, value: x.value })) }]
    });
  }
  function bar(id, rows) {
    baseChart(id, {
      color: ['#174c4f'],
      tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, backgroundColor: 'rgba(18,59,63,.95)', borderWidth: 0, textStyle: { color: '#fff' } },
      grid: { left: 18, right: 18, top: 24, bottom: 64, containLabel: true },
      xAxis: { type: 'category', data: (rows || []).map(x => x.name), axisLabel: { interval: 0, rotate: 22, color: textColor, fontSize: 11, width: 92, overflow: 'truncate' }, axisLine: { lineStyle: { color: '#d6e3e0' } }, axisTick: { show: false } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { color: textColor }, splitLine: { lineStyle: { color: '#e8efed', type: 'dashed' } } },
      series: [{ type: 'bar', data: (rows || []).map(x => x.value), barMaxWidth: 38, itemStyle: { borderRadius: [7, 7, 0, 0], color: '#1f666a' }, emphasis: { itemStyle: { color: '#e6a43c' } } }]
    });
  }
  async function load(range) {
    root.querySelectorAll('[data-range]').forEach(btn => btn.classList.toggle('active', Number(btn.dataset.range) === range));
    const response = await fetch(`${ctx}/admin/statistics?range=${range}`, { credentials: 'same-origin', headers: { 'Accept': 'application/json', 'X-Requested-With': 'XMLHttpRequest' } });
    const payload = await response.json();
    if (!response.ok || !payload.success) throw new Error(payload.message || '统计数据加载失败');
    charts.forEach(c => c.dispose()); charts = [];
    const data = payload.data;
    bar('locationChart', data.locationDistribution);
    bar('categoryChart', data.categoryDistribution);
    pie('typeChart', data.typeDistribution, '物品类型', itemTypeLabels);
    pie('statusChart', data.statusDistribution, '物品状态', itemStatusLabels);
    baseChart('trendChart', {
      color: ['#d9862b', '#174c4f'],
      tooltip: { trigger: 'axis', backgroundColor: 'rgba(18,59,63,.95)', borderWidth: 0, textStyle: { color: '#fff' } },
      legend: { data: ['失物', '拾物'], bottom: 0, itemWidth: 18, textStyle: { color: textColor } },
      grid: { left: 20, right: 24, top: 28, bottom: 64, containLabel: true },
      xAxis: { type: 'category', boundaryGap: false, data: data.publishTrend.map(x => x.date.slice(5)), axisLabel: { color: textColor, rotate: Number(range) === 30 ? 38 : 0 }, axisLine: { lineStyle: { color: '#d6e3e0' } } },
      yAxis: { type: 'value', minInterval: 1, axisLabel: { color: textColor }, splitLine: { lineStyle: { color: '#e8efed', type: 'dashed' } } },
      series: [
        { name: '失物', type: 'line', smooth: true, symbolSize: 7, lineStyle: { width: 3 }, areaStyle: { opacity: .09 }, data: data.publishTrend.map(x => x.lostCount) },
        { name: '拾物', type: 'line', smooth: true, symbolSize: 7, lineStyle: { width: 3 }, areaStyle: { opacity: .08 }, data: data.publishTrend.map(x => x.foundCount) }
      ]
    });
    baseChart('completionChart', {
      series: [{ type: 'gauge', startAngle: 210, endAngle: -30, min: 0, max: 100, progress: { show: true, width: 16, itemStyle: { color: '#e6a43c' } }, axisLine: { lineStyle: { width: 16, color: [[1, '#e4efed']] } }, pointer: { show: false }, axisTick: { show: false }, splitLine: { show: false }, axisLabel: { show: false }, anchor: { show: false }, detail: { valueAnimation: true, formatter: '{value}%', fontSize: 28, fontWeight: 700, color: '#174c4f', offsetCenter: [0, '5%'] }, title: { show: true, offsetCenter: [0, '42%'], fontSize: 12, color: textColor }, data: [{ value: data.claimCompletionRate, name: '处理完成率' }] }]
    });
    root.dataset.loaded = 'true';
  }
  root.querySelectorAll('[data-range]').forEach(btn => btn.addEventListener('click', () => load(Number(btn.dataset.range)).catch(err => { if (window.appToast) appToast(err.message, 'danger'); })));
  window.addEventListener('resize', () => charts.forEach(c => c.resize()));
  load(Number(root.dataset.range || 7)).catch(err => { if (window.appToast) appToast(err.message, 'danger'); });
})();
