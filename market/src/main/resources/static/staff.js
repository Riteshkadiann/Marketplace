
import {api,fields,options,label,fresh,inputType,payload} from './shared.js';
const group=location.pathname.split('/').pop();
const editor=document.querySelector('#editor'), area=editor.querySelector('fieldset'), lines=document.querySelector('#lines');
const notice=document.querySelector('#feedback');
const data={};
let editing=null;
function node(tag,text) { const el=document.createElement(tag); if(text!==undefined) el.textContent=text; return el; }
function field(parent,key,caption,type,value,choices,required=true) {
  const wrap=node('label',caption), el=node(choices?'select':'input');
  if(choices) {
    el.append(new Option('Choose…',''));
    choices.forEach(([v,t])=>el.append(new Option(t,v)));
  } else { el.type=inputType(type); if(el.type==='number'){el.min=type==='money'?'0.01':'0';el.step=type==='money'?'0.01':'1';} }
  el.name=key;el.value=value??'';el.required=required;wrap.append(el);parent.append(wrap);return el;
}
function addLine() {
  const row=node('div');row.className='line';
  field(row,'productId','Product',null,'',data.products.filter(p=>p.status==='Available').map(p=>[p.id,label(p)+' ($'+p.price+')']));
  field(row,'units','Units','integer',1,null).min=1;
  const remove=node('button','Remove');remove.type='button';remove.onclick=()=>{row.remove();total();};row.append(remove);
  lines.insertBefore(row,lines.querySelector('button.add'));total();
}
function total(){
  const output=lines.querySelector('output');if(!output)return;
  const sum=[...lines.querySelectorAll('.line')].reduce((sum,row)=>sum+Number(data.products.find(p=>p.id===row.querySelector('select').value)?.price||0)*Number(row.querySelector('input').value),0);
  output.textContent=' Estimated total $'+sum.toFixed(2);
}
function form(record=null) {
  editing=record;area.replaceChildren();lines.replaceChildren();
  document.querySelector('#editorTitle').textContent=record?'Edit record':'Add record';
  const draft=record||fresh(group);
  if(group==='orders' && record) {
    field(area,'status','Order status',null,record.status,['Placed','Processing','Shipped','Delivered','Cancelled'].map(s=>[s,s]));
    if(record.status==='Placed')field(area,'shippingAddress','Shipping address','text',record.shippingAddress,null);
    return;
  }
  fields[group].forEach(([k,c,t])=>field(area,k,c,t,draft[k],options(t,data),t!=='optional'));
  if(group==='orders'){
    const add=node('button','Add product');add.className='add';add.type='button';add.onclick=addLine;lines.append(add,node('output'));addLine();
  }
}
function reload(message){sessionStorage.setItem('staff-message',message);location.reload();}
async function start(){
  [data.sellers,data.customers,data.products]=await Promise.all(['sellers','customers','products'].map(k=>api(k)));
  const search=document.querySelector('#search'), box=search.querySelector('fieldset'), query=new URLSearchParams(location.search);
  const filters=group==='products'?[['name','Product name'],['category','Category'],['sellerId','Seller','sellers']]:group==='orders'?[['customerId','Customer history','customers']]:[];
  filters.forEach(([k,c,t])=>field(box,k,c,t,query.get(k),options(t,data),false));
  search.querySelector('button').hidden=!filters.length;
  notice.textContent=sessionStorage.getItem('staff-message')||'';sessionStorage.removeItem('staff-message');form();
}
document.querySelector('#reset').onclick=()=>form();
lines.oninput=total;
editor.onsubmit=async e=>{
  e.preventDefault();
  try {
    const values=Object.fromEntries(new FormData(editor));
    let body=payload(group,values);
    if(group==='orders') {
      if(editing) body={status:values.status, ...(values.shippingAddress?{shippingAddress:values.shippingAddress}:{})};
      else body.items=[...lines.querySelectorAll('.line')].map(row=>({productId:row.querySelector('select').value,quantity:Number(row.querySelector('input').value)}));
    }
    await api(group+(editing?'/'+editing.id:''),editing?'PUT':'POST',body);reload('Saved successfully.');
  } catch(error){notice.textContent=error.message;}
};
document.addEventListener('click',async e=>{
  const {action,id}=e.target.dataset;if(!action)return;
  try {
    if(action==='delete'){if(confirm('Delete this record?')){await api(group+'/'+id,'DELETE');reload('Deleted.');}return;}
    const record=await api(group+'/'+id);
    if(action==='edit'){form(record);editor.scrollIntoView();}
    else document.querySelector('#detail').textContent=JSON.stringify(record,null,2);
  }catch(error){notice.textContent=error.message;}
});
start().catch(error=>notice.textContent=error.message);
