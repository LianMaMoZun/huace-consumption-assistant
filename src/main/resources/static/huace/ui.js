export const $ = (selector, root = document) => root.querySelector(selector);
export const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
export const escapeHTML = value => String(value ?? '').replace(/[&<>"']/g, c => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]));
const moneyFormatter = new Intl.NumberFormat('zh-CN', {style:'currency',currency:'CNY',minimumFractionDigits:2,maximumFractionDigits:2});
export const money = value => value === null || value === undefined || !Number.isFinite(Number(value)) ? '—' : moneyFormatter.format(Number(value));
export const percent = value => value === null || value === undefined || !Number.isFinite(Number(value)) ? '—' : Number(value).toFixed(1) + '%';
export const clamp = n => Math.min(100, Math.max(0, Number(n) || 0));
export const date = (d = new Date()) => `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;
export const monthNow = () => date().slice(0,7);
export const dateTime = (d = new Date()) => `${date(d)}T${String(d.getHours()).padStart(2,'0')}:${String(d.getMinutes()).padStart(2,'0')}`;
export function monthRange(month) {
  const [y,m] = month.split('-').map(Number);
  return {year:y,month:m,startDate:month+'-01',endDate:date(new Date(y,m,0))};
}
export function localDateLabel(value) {return value ? String(value).replace('T',' ').slice(0,16) : '—';}
export function statusText(message, type='empty') {
  return `<div class="notice ${type}" role="${type==='error'?'alert':'status'}">${escapeHTML(message)}</div>`;
}
export const icon = name => {
  const paths = {
    overview:'<rect x="3.5" y="3.5" width="7" height="7" rx="1.4"/><rect x="13.5" y="3.5" width="7" height="7" rx="1.4"/><rect x="3.5" y="13.5" width="7" height="7" rx="1.4"/><rect x="13.5" y="13.5" width="7" height="7" rx="1.4"/>',
    records:'<path d="M5 7h14M5 12h14M5 17h10"/><path d="M3 4v16h18V4z"/>',
    budgets:'<rect x="3" y="6" width="18" height="14" rx="2"/><path d="M3 10h18m-5 5h2M7 3h10"/>',
    assets:'<path d="m12 3 9 5v9l-9 5-9-5V8l9-5Zm0 10 9-5M12 13 3 8m9 5v9"/>',
    ai:'<path d="M12 3 14.6 9.4 21 12l-6.4 2.6L12 21l-2.6-6.4L3 12l6.4-2.6L12 3ZM5 3v4M3 5h4M19 17v4m-2-2h4"/>',
    income:'<path d="M6 17 18 5M8 5h10v10"/>',
    expense:'<path d="M6 7 18 19M8 19h10V9"/>',
    balance:'<path d="M3 8h18M3 16h18M8 4v8m8 0v8"/><circle cx="8" cy="8" r="2"/><circle cx="16" cy="16" r="2"/>',
    refresh:'<path d="M20 8a8 8 0 1 0 .1 8M20 3v5h-5"/>',
    send:'<path d="m3 3 18 9-18 9 4-9-4-9Zm4 9h14"/>',
    arrow:'<path d="M5 12h14m-6-6 6 6-6 6"/>',
    close:'<path d="m6 6 12 12M18 6 6 18"/>',
    menu:'<path d="M4 6h16M4 12h16M4 18h16"/>',
    check:'<path d="m4 12 5 5L20 6"/>'
  };
  return `<svg class="icon" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${paths[name] || paths.overview}</svg>`;
};
export function toast(message,type='success') {
  const t=document.createElement('div'); t.className='toast '+type;
  t.textContent=message; $('#toasts').append(t); setTimeout(()=>t.remove(),4500);
}
export function normalizedPage(data) {
  const content = Array.isArray(data?.content) ? data.content : (Array.isArray(data) ? data : []);
  const meta = data?.page || data || {};
  const total = Number(meta.totalElements ?? content.length);
  return {content, total:Number.isFinite(total)?total:content.length, pages:Math.max(0,Number(meta.totalPages ?? (content.length?1:0)) || 0)};
}
export function pagination(page,totalPages,total) {
  return `<div class="pagination"><span>共 ${escapeHTML(total)} 条</span><div><button class="button button-quiet" type="button" data-action="prev" ${page<=0?'disabled':''}>上一页</button><span>第 ${totalPages===0?0:page+1} / ${totalPages} 页</span><button class="button button-quiet" type="button" data-action="next" ${page+1>=totalPages?'disabled':''}>下一页</button></div></div>`;
}
export function field(label, name, value='', opts={}) {
  const {type='text',required=false,maxLength,placeholder='',step,min,max,autofocus=false,list,readonly=false}=opts;
  return `<label class="field"><span>${escapeHTML(label)} ${required?'<em>*</em>':''}</span><input name="${escapeHTML(name)}" type="${type}" value="${escapeHTML(value ?? '')}" placeholder="${escapeHTML(placeholder)}" ${required?'required':''} ${maxLength?'maxlength="'+maxLength+'"':''} ${step?'step="'+step+'"':''} ${min!==undefined?'min="'+min+'"':''} ${max!==undefined?'max="'+max+'"':''} ${autofocus?'autofocus':''} ${list?'list="'+escapeHTML(list)+'"':''} ${readonly?'readonly':''}></label>`;
}
export function showDialog({title,description='',body,submitLabel='保存',onSubmit,danger=false}) {
  const dialog=$('#dialog');
  if (dialog.open) return;
  dialog.innerHTML=`<form id="dialog-form"><div class="dialog-head"><div><h2 id="dialog-title">${escapeHTML(title)}</h2>${description?`<p>${escapeHTML(description)}</p>`:''}</div><button type="button" class="icon-button" data-close aria-label="关闭">${icon('close')}</button></div><div class="dialog-body">${body}<div class="form-error" id="dialog-error" role="alert" hidden></div></div><div class="dialog-actions"><button class="button button-quiet" type="button" data-close>取消</button><button type="submit" class="button ${danger?'button-danger':'button-primary'}" id="dialog-submit">${escapeHTML(submitLabel)}</button></div></form>`;
  let busy=false;
  const form=$('#dialog-form',dialog), error=$('#dialog-error',dialog), submit=$('#dialog-submit',dialog);
  const closer=()=>{if(!busy)dialog.close();};
  $$('[data-close]',dialog).forEach(b=>b.onclick=closer);
  dialog.oncancel=e=>{if(busy)e.preventDefault();};
  form.onsubmit=async e=>{
    e.preventDefault(); if(busy)return;
    busy=true; submit.disabled=true; error.hidden=true; submit.textContent='处理中…';
    try {
      await onSubmit(new FormData(form),form);
      dialog.close();
    } catch(err) {
      error.textContent=err.message||'操作未完成';error.hidden=false;
    } finally {busy=false;submit.disabled=false;submit.textContent=submitLabel;}
  };
  dialog.showModal();
}
export function confirmAction(title, description, onSubmit, submitLabel='确认', danger=true) {
  showDialog({title,body:`<p class="confirm-copy">${escapeHTML(description)}</p>`,submitLabel,onSubmit,danger});
}
export function amountValue(value) {
  const text=String(value).trim();
  if(!/^(?:\d{1,10})(?:\.\d{1,2})?$/.test(text)||Number(text)<=0) throw new Error('金额必须大于 0，最多 10 位整数和 2 位小数。');
  // 在 JSON 中保留十进制字符串；Jackson 将其绑定为 BigDecimal。
  return text;
}

/** Renders the small Markdown subset commonly used in AI answers, always escaping user/model text. */
export function answerHTML(value) {
  const lines=String(value??'').replace(/\r\n/g,'\n').split('\n');
  const inline=text=>{
    // Split inline tokens first, then escape the content of each token.
    const tokens=String(text).split(/(`[^`\n]+`|\*\*[^*\n]+\*\*)/g);
    return tokens.map(t=>t.startsWith('`')&&t.endsWith('`')&&t.length>1
      ?'<code>'+escapeHTML(t.slice(1,-1))+'</code>'
      :t.startsWith('**')&&t.endsWith('**')&&t.length>4
      ?'<strong>'+escapeHTML(t.slice(2,-2))+'</strong>'
      :escapeHTML(t)).join('');
  };
  // Only treat a group of lines as a table when it has a valid delimiter row.
  // Escape every cell before adding safe HTML tags.
  const tableCells = raw => {
    let text=String(raw).trim();
    if(!text.includes('|'))return null;
    // Some text exporters escape all table pipes. Accept that exact pattern.
    if(text.startsWith('\\|')&&text.endsWith('\\|')&&!/(^|[^\\])\|/.test(text)) {
      text=text.replace(/\\\|/g,'|');
    }
    let cells=[],part='',inCode=false;
    for(let i=0;i<text.length;i++){
      const ch=text[i];
      if(ch==='\\'&&text[i+1]==='|'){part+='|';i++;continue;}
      if(ch==='`'){inCode=!inCode;part+=ch;continue;}
      if(ch==='|'&&!inCode){cells.push(part.trim());part='';continue;}
      part+=ch;
    }
    cells.push(part.trim());
    if(text.startsWith('|'))cells.shift();
    if(text.endsWith('|')&&!text.endsWith('\\|'))cells.pop();
    return cells.length>=2?cells:null;
  };
  const alignment = raw => /^:?-{3,}:?$/.test(raw)
    ? raw.endsWith(':') ? raw.startsWith(':')?'center':'right':'left'
    : null;
  const nextLine = start => {let i=start;while(i<lines.length&&!lines[i].trim())i++;return i;};
  const renderTable = (start) => {
    const headers=tableCells(lines[start]);
    if(!headers)return null;
    const dividerIndex=nextLine(start+1);
    const divider=tableCells(lines[dividerIndex]??'');
    if(!divider||divider.length!==headers.length)return null;
    const alignments=divider.map(alignment);
    if(alignments.some(x=>x===null))return null;
    const alignClass=i=>alignments[i]==='right'?'chat-align-right':alignments[i]==='center'?'chat-align-center':'';
    const head=headers.map((cell,i)=>'<th scope="col" class="'+alignClass(i)+'">'+inline(cell)+'</th>').join('');
    let body='', last=dividerIndex;
    let cursor=nextLine(dividerIndex+1);
    while(cursor<lines.length){
      const cells=tableCells(lines[cursor]);
      if(!cells||cells.length!==headers.length||cells.every(x=>alignment(x)!==null))break;
      // A new header followed by another delimiter begins a separate table.
      const possibleDivider=tableCells(lines[nextLine(cursor+1)]??'');
      if(possibleDivider&&possibleDivider.length===cells.length&&possibleDivider.every(x=>alignment(x)!==null))break;
      body+='<tr>'+cells.map((cell,i)=>'<td class="'+alignClass(i)+'">'+inline(cell)+'</td>').join('')+'</tr>';
      last=cursor;cursor=nextLine(cursor+1);
    }
    return {html:'<div class="chat-table-scroll" tabindex="0" aria-label="AI 回答表格"><table class="chat-table"><thead><tr>'+head+'</tr></thead><tbody>'+body+'</tbody></table></div>',end:last};
  };
  let out='', code=null;
  for(let i=0;i<lines.length;i++){
    const line=lines[i];
    if(line.trim().startsWith('```')){
      if(code===null)code=[];
      else {out+='<pre><code>'+escapeHTML(code.join('\n'))+'</code></pre>';code=null;}
      continue;
    }
    if(code!==null){code.push(line);continue;}
    const table=renderTable(i);
    if(table){out+=table.html;i=table.end;continue;}
    if(!line.trim()){out+='<div class="chat-gap"></div>';continue;}
    const heading=line.match(/^#{1,6}\s+(.*)$/);
    if(heading){out+='<p class="chat-heading">'+inline(heading[1])+'</p>';continue;}
    const bullet=line.match(/^\s*[-*+]\s+(.*)$/);
    if(bullet){out+='<p class="chat-line chat-bullet">• '+inline(bullet[1])+'</p>';continue;}
    out+='<p class="chat-line">'+inline(line)+'</p>';
  }
  if(code!==null)out+='<pre><code>'+escapeHTML(code.join('\n'))+'</code></pre>';
  return out;
}
