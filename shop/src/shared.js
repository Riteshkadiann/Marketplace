
export const fields = {
  "sellers": [
    [
      "name",
      "Seller name"
    ],
    [
      "businessName",
      "Business name"
    ],
    [
      "email",
      "Email",
      "email"
    ],
    [
      "phone",
      "Phone",
      "tel"
    ],
    [
      "address",
      "Business address"
    ],
    [
      "registrationDate",
      "Registration date",
      "date"
    ],
    [
      "status",
      "Seller status",
      [
        "Active",
        "Inactive"
      ]
    ]
  ],
  "products": [
    [
      "name",
      "Product name"
    ],
    [
      "description",
      "Description"
    ],
    [
      "category",
      "Category"
    ],
    [
      "price",
      "Price ($)",
      "money"
    ],
    [
      "quantity",
      "Available quantity",
      "integer"
    ],
    [
      "imageUrl",
      "Image URL (optional)",
      "optional"
    ],
    [
      "sellerId",
      "Seller",
      "sellers"
    ],
    [
      "status",
      "Product status",
      [
        "Available",
        "Out of Stock",
        "Discontinued"
      ]
    ]
  ],
  "customers": [
    [
      "firstName",
      "First name"
    ],
    [
      "lastName",
      "Last name"
    ],
    [
      "email",
      "Email",
      "email"
    ],
    [
      "phone",
      "Phone",
      "tel"
    ],
    [
      "shippingAddress",
      "Shipping address"
    ],
    [
      "city",
      "City"
    ],
    [
      "country",
      "Country (optional)",
      "optional"
    ]
  ],
  "orders": [
    [
      "customerId",
      "Customer",
      "customers"
    ],
    [
      "shippingAddress",
      "Shipping address"
    ]
  ]
};
export const groups = Object.keys(fields);
export const title = (key) => key.charAt(0).toUpperCase() + key.slice(1);
export function label(row) {
  return row.name || [row.firstName, row.lastName].filter(Boolean).join(' ') || row.id;
}
export function fresh(group) {
  return Object.fromEntries(fields[group].map(([key,,type]) =>
    [key, Array.isArray(type) ? type[0] : type === 'date' ? new Date().toISOString().slice(0,10) : '']));
}
export function options(type, data) {
  if (Array.isArray(type)) return type.map(value => [value,value]);
  if (type === 'sellers' || type === 'customers') return data[type].map(row => [row.id,label(row)]);
  return null;
}
export function inputType(type) {
  if (type === 'money' || type === 'integer') return 'number';
  return ['email','tel','date'].includes(type) ? type : 'text';
}
export function payload(group, draft) {
  return Object.fromEntries(fields[group].map(([key,,type]) =>
    [key, ['money','integer'].includes(type) ? Number(draft[key]) : draft[key]]));
}
export async function api(path, method='GET', body) {
  const headers = {Accept:'application/json'};
  if (method !== 'GET') {
    const session = await api('session');
    headers[session.header] = session.token;
    if (body !== undefined) headers['Content-Type']='application/json';
  }
  const response = await fetch('/api/'+path,{method,headers,body:JSON.stringify(body)});
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || (response.status === 403 ? 'View-only account. A manager can make changes.' : 'Request failed ('+response.status+')'));
  }
  return response.status === 204 ? null : response.json();
}
