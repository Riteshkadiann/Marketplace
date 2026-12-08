
const market = db.getSiblingDB('comp303_market');
function sample(collection, doc) {
  const {_id,...values}=doc;
  market.getCollection(collection).updateOne({_id},{$setOnInsert:{...values,version:NumberLong('0')}},{upsert:true});
}
sample('sellers',{_id:'demo-seller',name:'Maya Chen',businessName:'Campus Supply',email:'maya@example.test',phone:'416-555-0110',address:'12 College Lane',registrationDate:ISODate('2026-12-01T00:00:00Z'),status:'Active'});
sample('customers',{_id:'demo-customer',firstName:'Alex',lastName:'Roy',email:'alex@example.test',phone:'416-555-0120',shippingAddress:'25 College Lane',city:'Toronto',country:'Canada'});
sample('products',{_id:'demo-book',name:'Grid notebook',description:'A5 graph paper',category:'Books',price:'8.50',quantity:3,sellerId:'demo-seller',status:'Available'});
sample('products',{_id:'demo-bag',name:'Canvas tote',description:'Natural cotton',category:'Clothing',price:'12.00',quantity:10,sellerId:'demo-seller',status:'Available'});
// The notebook quantity already reflects this one-unit historical sale.
sample('orders',{_id:'demo-order',customerId:'demo-customer',shippingAddress:'25 College Lane',items:[{productId:'demo-book',name:'Grid notebook',quantity:1,unitPrice:'8.50'}],total:'8.50',orderDate:ISODate('2026-12-01T15:00:00Z'),status:'Delivered'});
print('Sample records available in comp303_market.');
