/** 统一处理花策 ApiResponse<T>，不在浏览器保存或发送任何密钥。 */
export class ApiError extends Error {
  constructor(message, status = 0) {
    super(message); this.name = 'ApiError'; this.status = status;
  }
}
function urlFor(path, params = {}) {
  const search = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== '') search.set(key, String(value));
  }
  const query = search.toString();
  return '/api' + path + (query ? '?' + query : '');
}
export async function request(path, { method = 'GET', params, body, timeout = 15000 } = {}) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeout);
  try {
    const response = await fetch(urlFor(path, params), {
      method, signal: controller.signal, cache: 'no-store',
      headers: body === undefined ? { Accept: 'application/json' } : {
        Accept: 'application/json', 'Content-Type': 'application/json'
      },
      body: body === undefined ? undefined : JSON.stringify(body)
    });
    let result;
    try { result = await response.json(); } catch {
      throw new ApiError('服务器返回了无法解析的响应，请检查后端服务。', response.status);
    }
    if (!response.ok || result?.success !== true) {
      throw new ApiError(typeof result?.message === 'string' && result.message
        ? result.message : '请求失败（HTTP ' + response.status + '）', response.status);
    }
    return result.data;
  } catch (err) {
    if (err instanceof ApiError) throw err;
    if (err?.name === 'AbortError') {
      throw new ApiError(method === 'GET' ? '请求超时，请稍后重试。' : '请求等待超时，操作结果尚未确认。请刷新核对后再试。');
    }
    throw new ApiError('无法连接花策服务，请确认后端正在运行。');
  } finally { clearTimeout(timer); }
}
const pathId = id => encodeURIComponent(String(id));
export const api = {
  health: async () => {
    const c = new AbortController(); const timer = setTimeout(() => c.abort(), 5000);
    try {
      const r = await fetch('/api/health', {cache: 'no-store', signal: c.signal});
      if (!r.ok) throw new Error();
      return (await r.json()).status === 'UP';
    } catch { return false; } finally {clearTimeout(timer);}
  },
  records: params => request('/records', {params}),
  record: id => request('/records/' + pathId(id)),
  createRecord: body => request('/records', {method:'POST', body}),
  updateRecord: (id, body) => request('/records/' + pathId(id), {method:'PUT', body}),
  deleteRecord: id => request('/records/' + pathId(id), {method:'DELETE'}),
  stats: (startDate, endDate) => request('/records/statistics/range', {params:{startDate,endDate}}),
  categories: (startDate, endDate) => request('/records/statistics/categories/range', {params:{startDate,endDate}}),
  budgetStats: (year, month) => request('/budgets/statistics', {params: {year,month}}),
  saveBudget: body => request('/budgets', {method:'POST',body}),
  deleteBudget: (year,month) => request('/budgets', {method:'DELETE',params:{year,month}}),
  assets: ({page,size,mode,category}) => request(mode === 'category' && category ? '/assets/category' : mode === 'active' || mode === 'retired' ? '/assets/retired' : '/assets', {
    params: {page,size,category:mode==='category'?category:undefined,retired:mode==='active'?false:mode==='retired'?true:undefined}
  }),
  asset: id => request('/assets/' + pathId(id)),
  createAsset: body => request('/assets', {method:'POST',body}),
  updateAsset: (id, body) => request('/assets/' + pathId(id), {method:'PUT',body}),
  deleteAsset: id => request('/assets/' + pathId(id), {method:'DELETE'}),
  retireAsset: (id,retirementDate) => request('/assets/' + pathId(id) + '/retire', {method:'PATCH',params:{retirementDate}}),
  restoreAsset: id => request('/assets/' + pathId(id) + '/restore', {method:'PATCH'}),
  ask: question => request('/ai/ask', {method:'POST',body:{question},timeout:180000})
};
/** 当前后端未设置预算时返回 400 + 特定业务提示；其他错误保留。 */
export async function readBudget(year, month) {
  try { return await api.budgetStats(year, month); }
  catch (err) {
    if (err instanceof ApiError && err.status === 400 && err.message === '该月份尚未设置预算') return null;
    throw err;
  }
}
