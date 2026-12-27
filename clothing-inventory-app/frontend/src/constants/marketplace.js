export const categories = [
  {value:'CARPENTER',label:'Carpenter',icon:'⌁',tone:'wood',image:'https://images.unsplash.com/photo-1504148455328-c376907d081c?auto=format&fit=crop&w=640&q=80'},
  {value:'FURNITURE',label:'Furniture',icon:'⌂',tone:'wood',image:'https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=640&q=80'},
  {value:'PAINT_SHOP',label:'Paint shop',icon:'◒',tone:'paint',image:'https://images.unsplash.com/photo-1562259949-e8e7689d7828?auto=format&fit=crop&w=640&q=80'},
  {value:'PETROL_PUMP',label:'Petrol pump',icon:'◉',tone:'fuel',image:'https://images.unsplash.com/photo-1545262810-77515befe149?auto=format&fit=crop&w=640&q=80'},
  {value:'TILES_SHOP',label:'Tiles shop',icon:'▦',tone:'tile',image:'https://images.unsplash.com/photo-1618221195710-dd6b41faaea6?auto=format&fit=crop&w=640&q=80'},
  {value:'ELECTRIC_SHOP',label:'Electric shop',icon:'ϟ',tone:'electric',image:'https://images.unsplash.com/photo-1621905251918-48416bd8575a?auto=format&fit=crop&w=640&q=80'},
  {value:'CLOTHING',label:'Clothing',icon:'⌑',tone:'cloth',image:'https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&w=640&q=80'},
  {value:'OTHER',label:'More shops',icon:'＋',tone:'other',image:'https://images.unsplash.com/photo-1441986300917-64674bd600d8?auto=format&fit=crop&w=640&q=80'},
];

export const blankProduct = {sku:'',name:'',category:'',description:'',size:'',color:'',price:'',discountPercent:'0',stock:'0',imageUrl:''};
export const money = value => new Intl.NumberFormat('en-IN',{style:'currency',currency:'INR',maximumFractionDigits:2}).format(Number(value||0));
export const categoryLabel = value => categories.find(category=>category.value===value)?.label || value || 'Local shop';
