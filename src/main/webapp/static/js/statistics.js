(function () {
  'use strict';
  const root = document.getElementById('statisticsRoot');
  if (!root || !window.echarts) return;
  const ctx = document.body.dataset.contextPath || '';
  let charts = [];
  function palette() { return ['#124e66', '#2d8ca3', '#f0a43a', '#e9784d', '#6c8b74', '#8d78b5', '#b7a58f']; }
  function baseChart(id, option) {
    const el = document.getElementById(id); if (!el) return;
    const chart = echarts.init(el); chart.setOption(option); charts.push(chart);
  }
  function pie(id, rows, name) {
    baseChart(id, { color: palette(), tooltip: { trigger: 'item' }, legend: { bottom: 0, type: 'scroll' }, series: [{ name, type: 'pie', radius: ['38%', '68%'], center: ['50%', '44%'], label: { formatter: '{b}\n{d}%' }, data: (rows || []).map(x => ({ name: x.name, value: x.value })) }] });
  }
  function bar(id, rows) {
    baseChart(id, { color: ['#124e66'], tooltip: { trigger: 'axis' }, grid: { left: 42, right: 20, top: 30, bottom: 58, containLabel: true }, xAxis: { type: 'category', data: (rows || []).map(x => x.name), axisLabel: { interval: 0, rotate: 25 } }, yAxis: { type: 'value', minInterval: 1 }, series: [{ type: 'bar', data: (rows || []).map(x => x.value), barMaxWidth: 42, itemStyle: { borderRadius: [6, 6, 0, 0] } }] });
  }
  async function load(range) {
    root.querySelectorAll('[data-range]').forEach(btn => btn.classList.toggle('active', Number(btn.dataset.range) === range));
    const response = await fetch(`${ctx}/admin/statistics?range=${range}`, { credentials: 'same-origin', headers: { 'Accept': 'application/json', 'X-Requested-With': 'XMLHttpRequest' } });
    const payload = await response.json();
    if (!response.ok || !payload.success) throw new Error(payload.message || '\u7edf\u8ba1\u6570\u636e\u52a0\u8f7d\u5931\u8d25');
    charts.forEach(c => c.dispose()); charts = [];
    const data = payload.data;
    bar('locationChart', data.locationDistribution);
    bar('categoryChart', data.categoryDistribution);
    pie('typeChart', data.typeDistribution, '\u7269\u54c1\u7c7b\u578b');
    pie('statusChart', data.statusDistribution, '\u7269\u54c1\u72b6\u6001');
    baseChart('trendChart', { color: ['#e9784d', '#124e66'], tooltip: { trigger: 'axis' }, legend: { data: ['\u5931\u7269', '\u62fe\u7269'], bottom: 0 }, grid: { left: 42, right: 20, top: 30, bottom: 58, containLabel: true }, xAxis: { type: 'category', data: data.publishTrend.map(x => x.date.slice(5)) }, yAxis: { type: 'value', minInterval: 1 }, series: [{ name: '\u5931\u7269', type: 'line', smooth: true, symbolSize: 7, areaStyle: { opacity: .12 }, data: data.publishTrend.map(x => x.lostCount) }, { name: '\u62fe\u7269', type: 'line', smooth: true, symbolSize: 7, areaStyle: { opacity: .12 }, data: data.publishTrend.map(x => x.foundCount) }] });
    baseChart('completionChart', { series: [{ type: 'gauge', startAngle: 210, endAngle: -30, min: 0, max: 100, progress: { show: true, width: 18, itemStyle: { color: '#f0a43a' } }, axisLine: { lineStyle: { width: 18, color: [[1, '#dce7ea']] } }, pointer: { show: false }, axisTick: { show: false }, splitLine: { show: false }, axisLabel: { show: false }, detail: { valueAnimation: true, formatter: '{value}%', fontSize: 28, color: '#124e66' }, data: [{ value: data.claimCompletionRate }] }] });
    root.dataset.loaded = 'true';
  }
  root.querySelectorAll('[data-range]').forEach(btn => btn.addEventListener('click', () => load(Number(btn.dataset.range)).catch(err => { if (window.appToast) appToast(err.message, 'danger'); })));
  window.addEventListener('resize', () => charts.forEach(c => c.resize()));
  load(Number(root.dataset.range || 7)).catch(err => { if (window.appToast) appToast(err.message, 'danger'); });
})();
