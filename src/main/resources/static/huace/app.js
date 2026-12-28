import {api,readBudget} from './api.js';
import {$,$$,escapeHTML as e,money,percent,clamp,date,monthNow,dateTime,monthRange,localDateLabel,statusText,icon,toast,normalizedPage,pagination,field,showDialog,confirmAction,amountValue,answerHTML} from './ui.js';

const pages = {
  overview:{label:'总览',subtitle:'从真实收支、预算和物品资产了解你的消费情况。'},
  records:{label:'收支记录',subtitle:'记录每一笔收入与支出，按类型或分类查询。'},
  budgets:{label:'月度预算',subtitle:'按月设置预算，跟踪实际支出与剩余可用额度。'},
  assets:{label:'物品资产',subtitle:'管理耐用品，关注持有天数、日均成本和退役状态。'},
  ai:{label:'AI 消费助手',subtitle:'结合花策中的业务数据，分析消费与购买决策。'}
};
const state = {route:'overview',overviewMonth:monthNow(),budgetMonth:monthNow(),recordPage:0,recordType:'',recordCategory:'',assetPage:0,assetMode:'all',assetCategory:'',messages:[],asking:false};
const size = 12;
let revision=0;
const main=$('#main');
const routeName=()=>Object.hasOwn(pages,location.hash.slice(1))?location.hash.slice(1):'overview';
const isCurrent=(rev,route)=>rev===revision&&state.route===route;
const navigate=route=>{if(route===routeName())render();else location.hash=route;};
const pageTitle=(route,action='')=>`<div class="page-title"><div><h1>${pages[route].label}</h1><p>${pages[route].subtitle}</p></div>${action?'<div class="page-actions">'+action+'</div>':''}</div>`;
const refreshButton=`<button type="button" class="button button-quiet" data-action="refresh">${icon('refresh')} 刷新</button>`;
const monthControl=(value,id)=>`<label class="month-control"><span>统计月份</span><input id="${id}" type="month" value="${e(value)}" min="1900-01" max="9999-12" aria-label="统计月份"></label>`;
const card=(title,value,subtitle='',color='',symbol='overview')=>`<section class="metric-card"><div class="metric-top"><span>${e(title)}</span><span class="metric-icon ${color}">${icon(symbol)}</span></div><strong class="metric-value ${color}">${value}</strong><div class="metric-note">${e(subtitle)}</div></section>`;
const panel=(title,sub,body,extra='')=>`<section class="panel"><div class="panel-head"><div><h2>${e(title)}</h2>${sub?`<p>${e(sub)}</p>`:''}</div>${extra}</div>${body}</section>`;
const actionLink=(text,action)=>`<button class="text-button" type="button" data-action="${action}">${e(text)} ${icon('arrow')}</button>`;
const loading=()=>statusText('正在获取数据…','loading');
const error=err=>statusText(err?.message||'加载失败，请重试。','error');
const moneyTone=n=>Number(n)<0?'negative':'positive';
function bind(selector,event,fn,root=main){$(selector,root)?.addEventListener(event,fn);}
function initNav(){
  $('#nav').innerHTML=Object.entries(pages).map(([key,p])=>`<a href="#${key}" data-route="${key}" aria-label="${p.label}">${icon(key)}<span>${p.label}</span></a>`).join('');
  $('#today').textContent=new Intl.DateTimeFormat('zh-CN',{month:'long',day:'numeric',weekday:'short'}).format(new Date());
}
async function refreshHealth(){
  const healthy=await api.health();
  $('#service-state').classList.toggle('online',healthy);
  $('#service-state').classList.toggle('offline',!healthy);
  $('#service-state').innerHTML='<i></i> '+(healthy?'后端服务在线':'后端服务未连接');
}
function updateNav(){
  $$('#nav a').forEach(link=>{
    const active=link.dataset.route===state.route;
    link.classList.toggle('active',active);
    if(active)link.setAttribute('aria-current','page');else link.removeAttribute('aria-current');
  });
  $('#breadcrumb').textContent=pages[state.route].label;
  document.title=pages[state.route].label+' · 花策 Huace';
}
function render(){
  state.route=routeName();
  const rev=++revision;
  updateNav();
  const views={overview:renderOverview,records:renderRecords,budgets:renderBudgets,assets:renderAssets,ai:renderAi};
  views[state.route](rev);
}
function bindRefresh(){bind('[data-action="refresh"]','click',()=>{refreshHealth();render();});}
function linkActions(){
  $$('[data-action^="go:"]',main).forEach(b=>b.onclick=()=>{const route=b.dataset.action.slice(3);if(route==='budgets'&&state.route==='overview')state.budgetMonth=state.overviewMonth;navigate(route);});
}
function budgetInner(data,{compact=false}={}){
  if(data===null){
    return `<div class="budget-empty"><span class="empty-mark">${icon('budgets')}</span><h3>这个月尚未设置预算</h3><p>设置预算后即可查看使用率、剩余额度和超支情况。</p><button type="button" class="button button-primary" data-action="${compact?'go:budgets':'set-budget'}">设置月度预算</button></div>`;
  }
  const over=Boolean(data.overBudget);
  return `<div class="budget-content"><div class="budget-top"><div><span class="muted">剩余预算</span><div class="large-money ${over?'negative':''}">${e(money(data.remainingAmount))}</div></div><span class="pill ${over?'pill-warn':'pill-ok'}">${over?'已超支':'预算内'}</span></div>
    <div class="progress-track"><span class="${over?'over':''}" style="width:${clamp(data.usageRate)}%"></span></div>
    <div class="budget-progress-label"><span>已使用 ${e(percent(data.usageRate))}</span><span>100%</span></div>
    <div class="budget-detail"><div><span>预算金额</span><strong>${e(money(data.budgetAmount))}</strong></div><div><span>实际支出</span><strong>${e(money(data.actualExpense))}</strong></div></div>
    ${over?`<p class="budget-alert">超支 ${e(money(Math.abs(Number(data.remainingAmount))))}</p>`:''}</div>`;
}
function renderCategories(rows){
  if(!Array.isArray(rows)||!rows.length)return statusText('这个月暂无支出分类数据。');
  const counts=rows.map(r=>Math.max(0,Number(r.totalAmount)||0));
  const total=counts.reduce((a,b)=>a+b,0);
  return `<div class="category-list">${rows.map((r,i)=>{
    const amount=counts[i];const share=total?amount/total*100:0;
    return `<div class="category-item"><div class="category-info"><span class="category-name"><i class="color-dot c${i%6}"></i>${e(r.category)}</span><div><strong>${e(money(r.totalAmount))}</strong><small>${share.toFixed(1)}%</small></div></div><div class="category-track"><span class="c${i%6}" style="width:${clamp(share)}%"></span></div></div>`;
  }).join('')}</div>`;
}
function recordsTable(rows,{compact=false}={}){
  if(!rows.length)return statusText('还没有消费记录。');
  return `<div class="table-scroll"><table><thead><tr><th>分类 / 备注</th><th>时间</th>${compact?'':'<th>类型</th><th>支付方式</th>'}<th class="numeric">金额</th>${compact?'':'<th class="actions-col">操作</th>'}</tr></thead><tbody>${rows.map(r=>{
    const income=r.type==='INCOME';
    return `<tr><td><div class="record-cell"><span class="record-icon ${income?'positive':'neutral'}">${icon(income?'income':'expense')}</span><span><strong>${e(r.category || '未分类')}</strong><small>${e(r.description || '无备注')}</small></span></div></td><td class="date-cell">${e(localDateLabel(r.transactionTime))}</td>${compact?'':`<td><span class="pill ${income?'pill-ok':'pill-neutral'}">${income?'收入':'支出'}</span></td><td>${e(r.paymentMethod || '—')}</td>`}<td class="numeric amount-cell ${income?'positive':''}">${income?'+':'−'}${e(money(r.amount))}</td>${compact?'':`<td><div class="row-actions"><button type="button" class="text-button" data-edit-record="${e(r.id)}">编辑</button><button type="button" class="text-button danger-text" data-delete-record="${e(r.id)}">删除</button></div></td>`}</tr>`;
  }).join('')}</tbody></table></div>`;
}
async function renderOverview(rev){
  main.innerHTML=pageTitle('overview',monthControl(state.overviewMonth,'overview-month')+refreshButton)+
    '<div class="metrics-grid" id="overview-metrics">'+loading()+'</div>'+
    '<div class="overview-grid" id="overview-secondary"><div id="category-panel"></div><div id="budget-panel"></div></div>'+
    '<div id="recent-panel"></div>';
  $('#category-panel').innerHTML=panel('支出分类','所选月份分类金额与占比',loading());
  $('#budget-panel').innerHTML=panel('预算执行','所选月份的实际情况',loading());
  $('#recent-panel').innerHTML=panel('最新记录','按交易时间排序的最新 5 笔收支',loading(),actionLink('全部记录','go:records'));
  bind('#overview-month','change',evt=>{if(evt.target.value){state.overviewMonth=evt.target.value;render();}});
  bindRefresh();linkActions();
  const {year,month,startDate,endDate}=monthRange(state.overviewMonth);
  const tasks=[
    api.stats(startDate,endDate).then(data=>{
      if(!isCurrent(rev,'overview'))return;
      $('#overview-metrics').innerHTML=card('月度收入',e(money(data.totalIncome)),'所选月份实际收入','positive','income')+
      card('月度支出',e(money(data.totalExpense)),'所选月份实际支出','','expense')+
      card('收支结余',e(money(data.balance)),'收入减去支出',moneyTone(data.balance),'balance');
    }).catch(err=>{if(isCurrent(rev,'overview'))$('#overview-metrics').innerHTML=error(err);}),
    api.categories(startDate,endDate).then(data=>{if(isCurrent(rev,'overview'))$('#category-panel').innerHTML=panel('支出分类','所选月份分类金额与占比',renderCategories(data));}).catch(err=>{if(isCurrent(rev,'overview'))$('#category-panel').innerHTML=panel('支出分类','',error(err));}),
    readBudget(year,month).then(data=>{
      if(!isCurrent(rev,'overview'))return;
      $('#budget-panel').innerHTML=panel('预算执行','收支结余与剩余预算分别计算',budgetInner(data,{compact:true}),actionLink('管理预算','go:budgets'));
      $$('[data-action="go:budgets"]',$('#budget-panel')).forEach(b=>b.onclick=()=>{state.budgetMonth=state.overviewMonth;navigate('budgets');});
    }).catch(err=>{if(isCurrent(rev,'overview'))$('#budget-panel').innerHTML=panel('预算执行','',error(err));}),
    api.records({page:0,size:5}).then(data=>{
      if(!isCurrent(rev,'overview'))return;
      $('#recent-panel').innerHTML=panel('最新记录','按交易时间排序的最新 5 笔收支',recordsTable(normalizedPage(data).content,{compact:true}),actionLink('全部记录','go:records'));linkActions();
    }).catch(err=>{if(isCurrent(rev,'overview'))$('#recent-panel').innerHTML=panel('最新记录','',error(err),actionLink('全部记录','go:records'));linkActions();})
  ];
  await Promise.allSettled(tasks);
}
const expenseCategories=['餐饮','交通','购物','日用','学习','娱乐','医疗','通讯','住房','其他'];
const incomeCategories=['生活费','工资','实习收入','奖金','兼职','退款','其他'];
const paymentMethods=['微信支付','支付宝','银行卡','现金','其他'];
const datalist=(id,values)=>`<datalist id="${id}">${values.map(v=>`<option value="${e(v)}"></option>`).join('')}</datalist>`;
function openRecord(record=null){
  const editing=Boolean(record);
  const currentType=record?.type==='INCOME'?'INCOME':'EXPENSE';
  showDialog({
    title:editing?'编辑收支记录':'记一笔',
    description:'金额与分类必填，备注和支付方式可按需填写。',
    body:`<div class="amount-form">${field('金额（元）','amount',record?.amount ?? '',{required:true,placeholder:'0.00',autofocus:true,maxLength:13})}</div>
    <fieldset class="segmented-field"><legend>收支类型</legend><label><input type="radio" name="type" value="EXPENSE" ${currentType==='EXPENSE'?'checked':''}><span>支出</span></label><label><input type="radio" name="type" value="INCOME" ${currentType==='INCOME'?'checked':''}><span>收入</span></label></fieldset>
    ${field('分类','category',record?.category ?? '',{required:true,maxLength:50,placeholder:'例如：餐饮',list:'record-category-list'})}
    <div class="quick-categories" id="quick-categories"></div>
    ${datalist('record-category-list',[...new Set([...expenseCategories,...incomeCategories])])}
    ${field('备注','description',record?.description ?? '',{maxLength:255,placeholder:'这笔钱花在哪里了？'})}
    <div class="form-grid">${field('交易时间','transactionTime',record?.transactionTime?String(record.transactionTime).slice(0,19):dateTime(),{type:'datetime-local',required:true,step:'1'})}
    ${field('支付方式','paymentMethod',record?.paymentMethod ?? '',{maxLength:30,placeholder:'可选',list:'payment-list'})}</div>${datalist('payment-list',paymentMethods)}`,
    onSubmit:async form=>{
      const body={amount:amountValue(form.get('amount')),type:form.get('type'),category:String(form.get('category')).trim(),
        description:String(form.get('description')).trim(),transactionTime:String(form.get('transactionTime')),paymentMethod:String(form.get('paymentMethod')).trim()};
      if(!body.category)throw new Error('消费分类不能为空');
      if(editing)await api.updateRecord(record.id,body);else await api.createRecord(body);
      toast(editing?'收支记录已更新':'已记录一笔'+(body.type==='INCOME'?'收入':'支出'));
      if(!editing)state.recordPage=0;
      render();
    }
  });
  const dialog=$('#dialog');
  const updateChoices=()=>{
    const checked=$('input[name="type"]:checked',dialog)?.value;
    $('#quick-categories',dialog).innerHTML=(checked==='INCOME'?incomeCategories:expenseCategories).map(c=>`<button type="button" class="chip" data-category="${e(c)}">${e(c)}</button>`).join('');
    $$('[data-category]',dialog).forEach(btn=>btn.onclick=()=>{$('[name="category"]',dialog).value=btn.dataset.category;});
  };
  $$('input[name="type"]',dialog).forEach(input=>input.addEventListener('change',updateChoices));updateChoices();
}
async function editRecord(id){
  try{openRecord(await api.record(id));}catch(err){toast(err.message,'error');}
}
async function renderRecords(rev){
  main.innerHTML=pageTitle('records',refreshButton+`<button class="button button-primary" data-action="new-record" type="button">＋ 新增记录</button>`)+
    `<section class="panel table-panel"><form class="filter-bar" id="record-filter"><label class="filter"><span>类型</span><select name="type"><option value="">全部收支</option><option value="EXPENSE" ${state.recordType==='EXPENSE'?'selected':''}>支出</option><option value="INCOME" ${state.recordType==='INCOME'?'selected':''}>收入</option></select></label>
    <label class="filter"><span>分类</span><input name="category" value="${e(state.recordCategory)}" maxlength="50" placeholder="输入完整分类名称"></label><button type="submit" class="button button-primary">查询</button><button type="button" class="button button-quiet" data-action="clear-filter">重置</button></form><div id="record-table">${loading()}</div></section>`;
  bindRefresh();bind('[data-action="new-record"]','click',()=>openRecord());
  bind('#record-filter','submit',ev=>{ev.preventDefault();const fd=new FormData(ev.target);state.recordType=fd.get('type');state.recordCategory=String(fd.get('category')).trim();state.recordPage=0;render();});
  bind('[data-action="clear-filter"]','click',()=>{state.recordType='';state.recordCategory='';state.recordPage=0;render();});
  try{
    const data=normalizedPage(await api.records({page:state.recordPage,size,type:state.recordType,category:state.recordCategory}));
    if(!isCurrent(rev,'records'))return;
    if(state.recordPage>0&&state.recordPage>=data.pages){state.recordPage=Math.max(0,data.pages-1);render();return;}
    $('#record-table').innerHTML=recordsTable(data.content)+pagination(state.recordPage,data.pages,data.total);
    bind('[data-action="prev"]','click',()=>{state.recordPage--;render();});
    bind('[data-action="next"]','click',()=>{state.recordPage++;render();});
    $$('[data-edit-record]',main).forEach(btn=>btn.onclick=()=>editRecord(btn.dataset.editRecord));
    $$('[data-delete-record]',main).forEach(btn=>btn.onclick=()=>confirmAction('删除这笔收支？','该记录将从数据库删除，相关收支与预算统计也将变化。',async()=>{
      await api.deleteRecord(btn.dataset.deleteRecord);toast('记录已删除');render();
    },'删除'));
  }catch(err){if(isCurrent(rev,'records'))$('#record-table').innerHTML=error(err);}
}
function openBudget(data=null){
  const selected=state.budgetMonth;const {year,month}=monthRange(selected);
  showDialog({
    title:data?'调整月度预算':'设置月度预算',description:year+' 年 '+month+' 月',
    body:field('预算金额（元）','amount',data?.budgetAmount ?? '',{required:true,autofocus:true,maxLength:13,placeholder:'例如 1500.00'}),
    onSubmit:async f=>{
      await api.saveBudget({budgetYear:year,budgetMonth:month,amount:amountValue(f.get('amount'))});
      toast('月度预算已保存');render();
    }
  });
}
async function renderBudgets(rev){
  main.innerHTML=pageTitle('budgets',monthControl(state.budgetMonth,'budget-month')+refreshButton)+
  `<div id="budget-main" class="budget-page-grid">${loading()}</div>`;
  bind('#budget-month','change',ev=>{if(ev.target.value){state.budgetMonth=ev.target.value;render();}});bindRefresh();
  const selected=state.budgetMonth;const {year,month,startDate,endDate}=monthRange(selected);
  const [budget,stats]=await Promise.allSettled([readBudget(year,month),api.stats(startDate,endDate)]);
  if(!isCurrent(rev,'budgets'))return;
  const value=budget.status==='fulfilled'?budget.value:null;
  const left=budget.status==='rejected'?error(budget.reason):budgetInner(value);
  const headerActions=budget.status==='fulfilled'&&value?`<div class="row-actions"><button type="button" data-action="set-budget" class="button button-primary">调整预算</button><button type="button" data-action="delete-budget" class="button button-quiet danger-text">删除</button></div>`:'';
  const right=stats.status==='fulfilled'?`<div class="budget-stat-list"><div><span>当月收入</span><strong class="positive">${e(money(stats.value.totalIncome))}</strong></div><div><span>当月支出</span><strong>${e(money(stats.value.totalExpense))}</strong></div><div><span>收支结余</span><strong class="${moneyTone(stats.value.balance)}">${e(money(stats.value.balance))}</strong></div></div><p class="muted budget-footnote">收支结余 = 收入 − 支出；剩余预算 = 预算金额 − 实际支出。收入变化不会自动调整预算金额。</p>`:error(stats.reason);
  $('#budget-main').innerHTML=panel('月度预算',year+' 年 '+month+' 月',left,headerActions)+panel('同期收支','基于实际入账记录',right);
  $$('[data-action="set-budget"]',main).forEach(btn=>btn.onclick=()=>openBudget(value));
  bind('[data-action="delete-budget"]','click',()=>confirmAction('删除月度预算？','删除后，本月消费记录仍然保留，但预算统计将无法显示。',async()=>{
    await api.deleteBudget(year,month);toast('预算已删除');render();
  },'删除预算'));
}
const assetCategories=['手机','电脑','平板','耳机','数码配件','家电','服饰','运动装备','其他'];
function assetsCards(rows){
  if(!rows.length)return statusText('没有符合条件的物品资产。');
  return `<div class="asset-grid">${rows.map(a=>`<article class="asset-card"><div class="asset-head"><span class="asset-icon">${icon('assets')}</span><span class="pill ${a.retired?'pill-neutral':'pill-ok'}">${a.retired?'已退役':'在用'}</span></div>
  <h3>${e(a.name)}</h3><p class="muted asset-description">${e(a.category||'未分类')}${a.description?' · '+e(a.description):''}</p>
  <div class="asset-price"><span>购买价格</span><strong>${e(money(a.purchasePrice))}</strong></div>
  <div class="asset-data"><div><span>持有天数</span><strong>${e(a.holdingDays)} <small>天</small></strong></div><div><span>日均成本</span><strong class="accent">${e(money(a.dailyCost))}<small>/天</small></strong></div></div>
  <p class="asset-dates">购于 ${e(a.purchaseDate)}${a.retired&&a.retirementDate?' · 退役 '+e(a.retirementDate):''}</p>
  <div class="asset-actions"><button class="button button-quiet" type="button" data-edit-asset="${e(a.id)}">编辑</button><button class="button button-quiet" type="button" data-${a.retired?'restore':'retire'}-asset="${e(a.id)}">${a.retired?'恢复使用':'退役'}</button><button class="text-button danger-text" type="button" data-delete-asset="${e(a.id)}">删除</button></div></article>`).join('')}</div>`;
}
function openAsset(asset=null){
  const editing=Boolean(asset);
  showDialog({title:editing?'编辑物品资产':'新增物品资产',description:'记录耐用品的购入信息，日均成本由后端计算。',
    body:`${field('物品名称','name',asset?.name??'',{required:true,maxLength:100,autofocus:true,placeholder:'例如：vivo 手机'})}
    ${field('物品分类','category',asset?.category??'',{maxLength:50,placeholder:'例如：手机',list:'asset-category-list'})}${datalist('asset-category-list',assetCategories)}
    <div class="form-grid">${field('购买金额（元）','purchasePrice',asset?.purchasePrice??'',{required:true,maxLength:13,placeholder:'0.00'})}${field('购买日期','purchaseDate',asset?.purchaseDate??date(),{required:true,type:'date',max:date()})}</div>
    ${asset?.retired?field('退役日期','retirementDate',asset.retirementDate,{required:true,type:'date',max:date()}):''}
    <label class="field"><span>备注</span><textarea name="description" maxlength="500" rows="3" placeholder="可选，例如配置、保修情况">${e(asset?.description??'')}</textarea></label>`,
    onSubmit:async f=>{
      const body={name:String(f.get('name')).trim(),category:String(f.get('category')).trim()||null,purchasePrice:amountValue(f.get('purchasePrice')),purchaseDate:String(f.get('purchaseDate')),
        retirementDate:asset?.retired?String(f.get('retirementDate')):null,description:String(f.get('description')).trim()};
      if(!body.name)throw new Error('物品名称不能为空');
      if(body.retirementDate&&body.retirementDate<body.purchaseDate)throw new Error('退役日期不可早于购买日期');
      if(editing)await api.updateAsset(asset.id,body);else await api.createAsset(body);
      toast(editing?'物品资产已更新':'物品资产已添加');
      if(!editing){state.assetPage=0;state.assetMode='all';state.assetCategory='';}
      render();
    }
  });
}
function openRetire(asset){
  showDialog({title:'物品退役',description:asset.name,
    body:field('退役日期','retirementDate',date(),{required:true,type:'date',min:asset.purchaseDate,max:date()}),
    submitLabel:'确认退役',
    onSubmit:async f=>{await api.retireAsset(asset.id,f.get('retirementDate'));toast('物品已退役');render();}
  });
}
async function renderAssets(rev){
  const options=[['all','全部物品'],['active','在用'],['retired','已退役'],['category','按分类']];
  main.innerHTML=pageTitle('assets',refreshButton+'<button type="button" class="button button-primary" data-action="new-asset">＋ 新增物品</button>')+
  `<section class="panel table-panel"><form class="filter-bar" id="asset-filter"><label class="filter"><span>查询方式</span><select name="mode">${options.map(([key,label])=>`<option value="${key}" ${state.assetMode===key?'selected':''}>${label}</option>`).join('')}</select></label>
  <label class="filter" id="asset-category-field" ${state.assetMode==='category'?'':'hidden'}><span>分类</span><input name="category" maxlength="50" placeholder="例如：手机" value="${e(state.assetCategory)}" ${state.assetMode==='category'?'required':''}></label>
  <button class="button button-primary" type="submit">查询</button><button class="button button-quiet" type="button" data-action="clear-filter">重置</button></form><div id="asset-content">${loading()}</div></section>`;
  bindRefresh();bind('[data-action="new-asset"]','click',()=>openAsset());
  bind('[name="mode"]','change',evt=>{const active=evt.target.value==='category';$('#asset-category-field').hidden=!active;$('.filter [name="category"]',main).required=active;});
  bind('#asset-filter','submit',evt=>{
    evt.preventDefault();const fd=new FormData(evt.target),category=String(fd.get('category')).trim();
    if(fd.get('mode')==='category'&&!category){toast('请输入物品分类','error');return;}
    state.assetMode=fd.get('mode');state.assetCategory=category;state.assetPage=0;render();
  });
  bind('[data-action="clear-filter"]','click',()=>{state.assetMode='all';state.assetCategory='';state.assetPage=0;render();});
  try{
    const data=normalizedPage(await api.assets({page:state.assetPage,size,mode:state.assetMode,category:state.assetCategory}));
    if(!isCurrent(rev,'assets'))return;
    if(state.assetPage>0&&state.assetPage>=data.pages){state.assetPage=Math.max(0,data.pages-1);render();return;}
    $('#asset-content').innerHTML=assetsCards(data.content)+pagination(state.assetPage,data.pages,data.total);
    bind('[data-action="prev"]','click',()=>{state.assetPage--;render();});bind('[data-action="next"]','click',()=>{state.assetPage++;render();});
    const lookup=id=>data.content.find(a=>String(a.id)===String(id));
    $$('[data-edit-asset]',main).forEach(btn=>btn.onclick=async()=>{try{openAsset(await api.asset(btn.dataset.editAsset));}catch(err){toast(err.message,'error');}});
    $$('[data-retire-asset]',main).forEach(btn=>btn.onclick=()=>openRetire(lookup(btn.dataset.retireAsset)));
    $$('[data-restore-asset]',main).forEach(btn=>btn.onclick=()=>confirmAction('恢复使用？','该物品将清除退役日期，重新计算持有天数和日均成本。',async()=>{
      await api.restoreAsset(btn.dataset.restoreAsset);toast('物品已恢复使用');render();
    },'恢复',false));
    $$('[data-delete-asset]',main).forEach(btn=>btn.onclick=()=>confirmAction('删除物品资产？','该物品记录将永久删除。已记录的收支不会自动删除。',async()=>{
      await api.deleteAsset(btn.dataset.deleteAsset);toast('物品已删除');render();
    },'删除'));
  }catch(err){if(isCurrent(rev,'assets'))$('#asset-content').innerHTML=error(err);}
}
const suggestions=[
  '分析我本月的消费情况，哪些分类支出最多？',
  '我这个月的预算还剩多少？目前是否超支？',
  '如果本月再花 500 元，收支结余和预算会怎样变化？',
  '我现在有哪些正在使用的物品资产？'
];
// Treat model output as text. No raw model HTML, script execution or external links.
function messageHtml(m){
  const user=m.role==='user';return `<div class="chat-message ${user?'user':'assistant'}"><div class="chat-avatar">${user?'我':icon('ai')}</div><div class="chat-bubble"><div class="chat-author">${user?'你':'花策 AI'}${m.error?' · 请求失败':''}</div><div class="chat-text ${m.error?'error-text':''}">${user||m.error?e(m.content):answerHTML(m.content)}</div></div></div>`;
}
function renderAi(){
  main.innerHTML=pageTitle('ai',`<button class="button button-quiet" type="button" data-action="clear-chat" ${state.asking?'disabled':''}>清空记录</button>`)+
    `<div class="ai-layout"><section class="panel chat-panel"><div class="chat-head"><div class="ai-mark">${icon('ai')}</div><div><h2>花策消费助手</h2><p>DeepSeek · 业务数据查询与消费模拟</p></div><span class="pill pill-neutral">独立问答</span></div><div class="chat-history" id="chat-history" aria-live="polite">${state.messages.length?state.messages.map(messageHtml).join(''):`<div class="chat-welcome"><div class="welcome-icon">${icon('ai')}</div><h3>今天想了解什么？</h3><p>问问本月消费、预算，或者一次购买会带来怎样的影响。</p></div>`}${state.asking?'<div class="chat-pending"><span class="spinner"></span> 正在分析，请稍候…</div>':''}</div>
    <form id="chat-form" class="chat-form"><label class="sr-only" for="question">你的问题</label><textarea id="question" name="question" placeholder="例如：我想买一副 600 元的耳机，预算允许吗？" rows="3" required ${state.asking?'disabled':''}></textarea><div class="chat-form-footer"><span>每次提问需要包含必要背景，当前后端无多轮记忆。</span><button class="button button-primary" type="submit" ${state.asking?'disabled':''}>${icon('send')} ${state.asking?'分析中':'发送'}</button></div></form></section>
    <aside class="ai-aside"><section class="panel"><div class="panel-head"><div><h2>试试这些问题</h2><p>基于当前已实现的工具</p></div></div><div class="suggestions">${suggestions.map(t=>`<button type="button" class="suggestion" data-question="${e(t)}" ${state.asking?'disabled':''}>${e(t)}${icon('arrow')}</button>`).join('')}</div></section>
    <section class="panel ai-boundary"><h2>能力范围</h2><ul><li>读取本月收支与分类统计</li><li>查询预算和物品资产</li><li>模拟一笔尚未发生的消费</li></ul><p>AI 查询和模拟均为只读，实际新增、修改或删除记录需要你主动操作。</p></section></aside></div>`;
  const history=$('#chat-history');history.scrollTop=history.scrollHeight;
  $$('[data-question]',main).forEach(btn=>btn.onclick=()=>{const q=$('#question');q.value=btn.dataset.question;q.focus();});
  bind('[data-action="clear-chat"]','click',()=>{if(!state.asking){state.messages=[];render();}});
  bind('#chat-form','submit',async evt=>{
    evt.preventDefault();const question=String(new FormData(evt.target).get('question')??'').trim();
    if(!question||state.asking)return;
    state.messages.push({role:'user',content:question});state.asking=true;render();
    try{
      const content=await api.ask(question);
      state.messages.push({role:'assistant',content:String(content??'未返回有效回答')});
    }catch(err){state.messages.push({role:'assistant',content:err.message,error:true});}
    finally{state.asking=false;if(state.route==='ai')render();}
  });
  bind('#question','keydown',evt=>{
    if(evt.key==='Enter'&&(evt.ctrlKey||evt.metaKey)){evt.preventDefault();$('#chat-form').requestSubmit();}
  });
}

initNav();
$('#quick-record').addEventListener('click',()=>openRecord());
window.addEventListener('hashchange',render);
refreshHealth();render();
