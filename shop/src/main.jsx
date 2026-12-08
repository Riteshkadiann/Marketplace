
import React, {useEffect,useState} from 'react';
import {createRoot} from 'react-dom/client';
import {api,fields,groups,title,label,fresh,options,inputType,payload} from './shared.js';
import './style.css';

function Field({caption,type,value,onChange,choices,required=true}) {
  const props={value:value??'',required,onChange:e=>onChange(e.target.value)};
  return <label>{caption}{choices
    ? <select {...props}><option value="">Choose…</option>{choices.map(([id,name])=><option key={id} value={id}>{name}</option>)}</select>
    : <input {...props} type={inputType(type)} min={type==='money'?0.01:0} step={type==='money'?0.01:1}/>}</label>;
}

function Dashboard({data,open}) {
  const low=data.products.filter(p=>p.quantity<=3 && p.status!=='Discontinued');
  return <><h1>Marketplace overview</h1><div className="cards">{groups.map(k=><article key={k}><strong>{data[k].length}</strong><button onClick={()=>open(k)}>{title(k)}</button></article>)}</div>
    <section><h2>Restock watch</h2>{low.length?<ul>{low.map(p=><li key={p.id}>{p.name} · {p.quantity} left</li>)}</ul>:<p>No active products at or below three units.</p>}</section></>;
}

function OrderLines({products,lines,setLines}) {
  function change(index,key,value){setLines(lines.map((line,i)=>i===index?{...line,[key]:value}:line));}
  const available=products.filter(p=>p.status==='Available');
  const total=lines.reduce((sum,line)=>sum+Number(products.find(p=>p.id===line.productId)?.price||0)*Number(line.quantity),0);
  return <><h3>Products in this order</h3>{lines.map((line,i)=><div className="line" key={i}>
    <Field caption="Product" choices={available.map(p=>[p.id,p.name+' · $'+p.price+' · '+p.quantity+' left'])} value={line.productId} onChange={v=>change(i,'productId',v)}/>
    <label>Units<input type="number" min="1" required value={line.quantity} onChange={e=>change(i,'quantity',e.target.value)}/></label>
    <button type="button" disabled={lines.length===1} onClick={()=>setLines(lines.filter((_,n)=>n!==i))}>Remove</button></div>)}
    <button type="button" className="secondary" onClick={()=>setLines([...lines,{productId:'',quantity:1}])}>Add product</button> <strong>Estimated total ${total.toFixed(2)}</strong></>;
}

function Editor({group,data,record,save,reset}) {
  const [draft,setDraft]=useState(()=>record||fresh(group));
  const [lines,setLines]=useState([{productId:'',quantity:1}]);
  const [busy,setBusy]=useState(false);
  function change(key,value){setDraft(old=>({...old,[key]:value}));}
  let controls=fields[group];
  const editingOrder=group==='orders' && record;
  if(editingOrder) controls=[...(record.status==='Placed'?[['shippingAddress','Shipping address']]:[]),['status','Order status',['Placed','Processing','Shipped','Delivered','Cancelled']]];
  async function submit(e) {
    e.preventDefault();setBusy(true);
    try{
      let body=payload(group,draft);
      if(editingOrder)body={status:draft.status,...(record.status==='Placed'?{shippingAddress:draft.shippingAddress}:{})};
      else if(group==='orders')body.items=lines.map(line=>({...line,quantity:Number(line.quantity)}));
      await save(record,body);
    }finally{setBusy(false);}
  }
  return <section><h2>{record?'Edit record':'Add record'}</h2><form onSubmit={submit}><fieldset>{controls.map(([key,caption,type])=>
    <Field key={key} caption={caption} type={type} value={draft[key]} choices={options(type,data)} required={type!=='optional'} onChange={v=>change(key,v)}/>)}</fieldset>
    {group==='orders'&&!record&&<OrderLines products={data.products} lines={lines} setLines={setLines}/>}
    <button disabled={busy}>Save</button>{record&&<button type="button" className="secondary" onClick={reset}>Close editor</button>}</form></section>;
}

function Records({group,data,refresh,notify}) {
  const [record,setRecord]=useState(null),[detail,setDetail]=useState(null),[revision,setRevision]=useState(0);
  const [query,setQuery]=useState({name:'',category:'',sellerId:'',customerId:''});
  function reset(){setRecord(null);setRevision(n=>n+1);}
  const rows=data[group].filter(r=>group==='products'?
    r.name.toLowerCase().includes(query.name.toLowerCase())&&r.category.toLowerCase().includes(query.category.toLowerCase())&&(!query.sellerId||r.sellerId===query.sellerId):
    group!=='orders'||!query.customerId||query.customerId===r.customerId);
  const filters=group==='products'?[['name','Product name'],['category','Category'],['sellerId','Seller','sellers']]:group==='orders'?[['customerId','Customer history','customers']]:[];
  async function action(which,row,body) {
    try{
      const path=group+(row?'/'+row.id:'');
      if(which==='Details'){setDetail(await api(path));return;}
      if(which==='Edit'){setRecord(await api(path));setRevision(n=>n+1);return;}
      if(which==='Delete'&&!window.confirm('Delete this record?'))return;
      await api(path,which==='Delete'?'DELETE':row?'PUT':'POST',body);
      reset();setDetail(null);await refresh();notify(which==='Delete'?'Deleted.':'Saved successfully.');
    }catch(e){notify(e.message);}
  }
  return <><h1>{title(group)}</h1>{filters.length>0&&<section><fieldset>{filters.map(([key,caption,type])=>
    <Field key={key} caption={caption} value={query[key]} choices={options(type,data)} required={false} onChange={v=>setQuery({...query,[key]:v})}/>)}</fieldset></section>}
    <section>{rows.length?<table><thead><tr><th>Record</th><th>Summary</th><th>Actions</th></tr></thead><tbody>{rows.map(row=><tr key={row.id}><td>{label(row)}</td><td>{group==='products'?row.quantity+' in stock · '+row.status:group==='orders'?'$'+Number(row.total).toFixed(2)+' · '+row.status:row.email}</td><td>{['Details','Edit','Delete'].map(which=><button key={which} onClick={()=>action(which,row)}>{which}</button>)}</td></tr>)}</tbody></table>:<p>No matching records.</p>}
    {detail&&<article><h3>Record details</h3><dl>{Object.entries(detail).map(([key,value])=><React.Fragment key={key}><dt><strong>{title(key.replace(/([A-Z])/g,' $1'))}</strong></dt><dd>{Array.isArray(value)?value.map((line,i)=><div key={i}>{line.quantity} × {line.name} at ${line.unitPrice}</div>):String(value??'')}</dd></React.Fragment>)}</dl><button onClick={()=>setDetail(null)}>Close</button></article>}</section>
    <Editor key={revision} group={group} data={data} record={record} reset={reset} save={(row,body)=>action('Save',row,body)}/></>;
}

function App(){
  const [group,open]=useState('dashboard'),[data,setData]=useState(null),[message,notify]=useState('');
  async function refresh(){const lists=await Promise.all(groups.map(k=>api(k)));setData(Object.fromEntries(groups.map((k,i)=>[k,lists[i]])));}
  useEffect(()=>{refresh().catch(e=>notify(e.message));},[]);
  function navigate(k){open(k);notify('');}
  return <><header><strong>Market Desk</strong><nav>{['dashboard',...groups].map(k=><button key={k} onClick={()=>navigate(k)}>{title(k)}</button>)}</nav></header>
    <main><p className="notice" role="status">{message}</p>{!data?<section><p>Connecting to the marketplace…</p><button onClick={()=>refresh().then(()=>notify('')).catch(e=>notify(e.message))}>Retry</button></section>:
    group==='dashboard'?<Dashboard data={data} open={navigate}/>:<Records key={group} group={group} data={data} refresh={refresh} notify={notify}/>}</main></>;
}
createRoot(document.getElementById('root')).render(<App/>);
