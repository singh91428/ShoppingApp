import React, {useCallback, useEffect, useMemo, useState} from 'react';
import {api} from './lib/api';
import {useOwnerProducts} from './hooks/useOwnerProducts';
import {categories,categoryLabel,money,blankProduct} from './constants/marketplace';
import Welcome from './components/Welcome';
import AdminDashboard from './components/AdminDashboard';
import CheckoutDialog from './components/dialogs/CheckoutDialog';
import OrderConfirmationDialog from './components/dialogs/OrderConfirmationDialog';
import ProductFormDialog from './components/dialogs/ProductFormDialog';
import ConfirmDialog from './components/dialogs/ConfirmDialog';
import MarketPage from './pages/MarketPage';
import ShopPage from './pages/ShopPage';
import OwnerDashboardPage from './pages/OwnerDashboardPage';
import {AdminLoginPage,OwnerLoginPage,OwnerRegisterPage} from './pages/AuthPages';

export default function App() {
  const [page,setPage]=useState('welcome');
  const [hoveredCategoryImage,setHoveredCategoryImage]=useState('');
  const [shopPhotoFiles,setShopPhotoFiles]=useState([]);
  const [admin,setAdmin]=useState(null);
  const [shops,setShops]=useState([]),[search,setSearch]=useState(''),[category,setCategory]=useState([]);
  const [activeShop,setActiveShop]=useState(null),[products,setProducts]=useState([]),[shopSearch,setShopSearch]=useState('');
  const [owner,setOwner]=useState(null),[productForm,setProductForm]=useState(null);
  const [productToDelete,setProductToDelete]=useState(null);
  const {products:ownerProducts,load:loadOwnerProducts,save:saveOwnerProduct,remove:removeOwnerProduct}=useOwnerProducts();
  const [cart,setCart]=useState({}),[checkout,setCheckout]=useState(false),[orderResult,setOrderResult]=useState(null);
  const [busy,setBusy]=useState(false),[error,setError]=useState(''),[notice,setNotice]=useState('');

  const loadShops=useCallback(async(q='',cat=[])=>{
    try { const selected=Array.isArray(cat)?cat:(cat?[cat]:[]); const queries=selected.length?selected.map(item=>`${item} ${q}`.trim()):[q]; const groups=await Promise.all(queries.map(query=>api('/api/shops?search='+encodeURIComponent(query)))); const unique=new Map(groups.flat().map(shop=>[shop.id,shop])); setShops([...unique.values()]); setError(''); }
    catch(e){setError('Could not load local shops. Make sure the backend is running. '+e.message);}
  },[]);
  const loadProducts=useCallback(async(id,q='')=>{try{setProducts(await api(`/api/shops/${id}/products?search=${encodeURIComponent(q)}`));setError('');}catch(e){setError(e.message);}},[]);
  useEffect(()=>{api('/api/owners/me').then(s=>{setOwner(s);setPage('owner');}).catch(()=>api('/api/admin/me').then(s=>{setAdmin(s);setPage('admin');}).catch(()=>{}));},[]);
  useEffect(()=>{if(page==='market')loadShops(search,category);},[page,search,category,loadShops]);
  useEffect(()=>{if(page==='owner')loadOwnerProducts().catch(err=>setError(err.message));},[page,loadOwnerProducts]);

  const cartItems=useMemo(()=>Object.values(cart),[cart]);
  const cartTotal=cartItems.reduce((sum,x)=>sum+Number(x.product.price)*(1-Number(x.product.discountPercent||0)/100)*x.quantity,0);
  function goMarket(cat=''){setCategory(cat?[cat]:[]);setSearch('');setPage('market');setError('');setNotice('');}
  async function openShop(s){setActiveShop(s);setShopSearch('');setProducts([]);setCart({});setPage('shop');await loadProducts(s.id);}
  function addToCart(product){setCart(old=>({...old,[product.id]:{product,quantity:Math.min(product.stock,(old[product.id]?.quantity||0)+1)}}));setNotice(`${product.name} added to your basket.`);}
  function setCartQty(product,qty){setCart(old=>{const next={...old};if(qty<1)delete next[product.id];else next[product.id]={product,quantity:Math.min(product.stock,qty)};return next;});}
  async function placeOrder(e){e.preventDefault();const form=new FormData(e.currentTarget);setBusy(true);setError('');try{
    const result=await api('/api/orders',{method:'POST',body:JSON.stringify({shopId:activeShop.id,customerName:form.get('customerName'),phone:form.get('phone'),fulfillment:form.get('fulfillment'),address:form.get('address'),items:cartItems.map(x=>({productId:x.product.id,quantity:x.quantity}))})});
    setOrderResult(result);setCart({});setCheckout(false);await loadProducts(activeShop.id,shopSearch);
  }catch(err){setError(err.message);}finally{setBusy(false);}}
  async function loginOwner(e){e.preventDefault();const form=new FormData(e.currentTarget);setBusy(true);setError('');try{const session=await api('/api/owners/login',{method:'POST',body:JSON.stringify({email:form.get('email'),password:form.get('password')})});setOwner(session);setPage('owner');}catch(err){setError(err.message);}finally{setBusy(false);}}
  async function loginAdmin(e){e.preventDefault();const form=new FormData(e.currentTarget);setBusy(true);setError('');try{const session=await api('/api/admin/login',{method:'POST',body:JSON.stringify({email:form.get('email'),password:form.get('password')})});setAdmin(session);setOwner(null);setPage('admin');}catch(err){setError(err.message);}finally{setBusy(false);}}
  async function registerOwner(e){e.preventDefault();const form=new FormData(e.currentTarget);const values=Object.fromEntries(form.entries());setBusy(true);setError('');try{const session=await api('/api/owners/register',{method:'POST',body:JSON.stringify(values)});setOwner(session);setPage('owner');}catch(err){setError(err.message);}finally{setBusy(false);}}
  async function logout(){try{await api('/api/owners/logout',{method:'POST'});}catch{}setOwner(null);setPage('welcome');}
  async function logoutAdmin(){try{await api('/api/admin/logout',{method:'POST'});}catch{}setAdmin(null);setPage('welcome');}
  async function saveProduct(e){e.preventDefault();const raw=Object.fromEntries(new FormData(e.currentTarget).entries());const data={...raw,price:Number(raw.price),discountPercent:Number(raw.discountPercent||0),stock:Number(raw.stock)};setBusy(true);setError('');try{await saveOwnerProduct(productForm.id,data);setProductForm(null);setNotice(productForm.id?'Product updated.':'Product added.');}catch(err){setError(err.message);}finally{setBusy(false);}}
  async function deleteProduct(p){setProductToDelete(p);}
  async function confirmDeleteProduct(){if(!productToDelete)return;setBusy(true);setError('');try{await removeOwnerProduct(productToDelete.id);setNotice('Product removed.');setProductToDelete(null);}catch(err){setError(err.message);}finally{setBusy(false);}}
  async function uploadShopPhotos(e){e.preventDefault();if(!shopPhotoFiles.length)return;const formElement=e.currentTarget;const form=new FormData(formElement);shopPhotoFiles.forEach(file=>form.append('images',file));setBusy(true);setError('');try{const response=await fetch('/api/owner/shop/images',{method:'POST',body:form,credentials:'include'});if(!response.ok){let message=`Upload failed (${response.status})`;try{message=(await response.json()).message||message;}catch{}throw new Error(message);}const shop=await response.json();setOwner(current=>({...current,shop}));setShopPhotoFiles([]);formElement.reset();setNotice('Shop photos added to your gallery.');}catch(err){setError(err.message);}finally{setBusy(false);}}
  async function removeShopPhoto(imageUrl){setBusy(true);setError('');try{await api('/api/owner/shop/images',{method:'DELETE',body:JSON.stringify({imageUrl})});setOwner(current=>{const images=(current.shop.images||[]).filter(url=>url!==imageUrl);return {...current,shop:{...current.shop,images,imageUrl:images[0]||null}};});setNotice('Shop photo removed.');}catch(err){setError(err.message);}finally{setBusy(false);}}
  const ownerProductRecords=ownerProducts.map(product=>({...product,name:product.name,secondary:`${product.sku} · ${product.category}`,priceDisplay:money(product.price),discountPriceDisplay:money(Number(product.price)*(1-Number(product.discountPercent||0)/100)),avatar:'✳'}));

  const clearError=()=>setError('');
  const goWelcome=()=>setPage('welcome');
  const goOwner=()=>setPage(owner?'owner':'owner-login');
  return <div className={`appShell ${hoveredCategoryImage?'categoryHoverActive':''}`} style={{'--page-category-image':hoveredCategoryImage?`url("${hoveredCategoryImage}")`:'none'}}>
    {page==='welcome'&&<Welcome onGuest={()=>goMarket()} onOwnerSubmit={loginOwner} onRegister={()=>{clearError();setPage('owner-register');}} onAdmin={()=>{clearError();setPage('admin-login');}} busy={busy} error={error} onErrorClear={clearError}/>}
    {page==='admin-login'&&<AdminLoginPage onBack={goWelcome} onSubmit={loginAdmin} busy={busy} error={error} onErrorClear={clearError}/>}
    {page==='admin'&&admin&&<AdminDashboard email={admin.email} onLogout={logoutAdmin}/>}
    {page==='market'&&<MarketPage shops={shops} search={search} setSearch={setSearch} category={category} setCategory={setCategory} loadShops={loadShops} onOpenShop={openShop} onRegister={()=>{clearError();setPage('owner-register');}} onHome={goWelcome} onOwner={goOwner} owner={owner} error={error} onErrorClear={clearError} setHoveredCategoryImage={setHoveredCategoryImage}/>}
    {page==='shop'&&<ShopPage shop={activeShop} products={products} shopSearch={shopSearch} setShopSearch={setShopSearch} loadProducts={loadProducts} onAddToCart={addToCart} cartItems={cartItems} cartTotal={cartTotal} onCheckout={()=>{setCheckout(true);clearError();}} onHome={()=>goMarket()} onOwner={goOwner} owner={owner} error={error} onErrorClear={clearError}/>}
    {page==='owner-login'&&<OwnerLoginPage onBack={goWelcome} onRegister={()=>{clearError();setPage('owner-register');}} onSubmit={loginOwner} busy={busy} error={error} onErrorClear={clearError}/>}
    {page==='owner-register'&&<OwnerRegisterPage onBack={goWelcome} onLogin={()=>setPage('owner-login')} onSubmit={registerOwner} busy={busy} error={error} onErrorClear={clearError}/>}
    {page==='owner'&&owner&&<OwnerDashboardPage owner={owner} products={ownerProducts} productRecords={ownerProductRecords} error={error} notice={notice} onClearNotice={()=>setNotice('')} onErrorClear={clearError} onAddProduct={()=>{setProductForm({...blankProduct});clearError();}} onOpenShop={openShop} onHome={()=>goMarket()} onOwner={()=>setPage('owner')} onLogout={logout} photoFiles={shopPhotoFiles} setPhotoFiles={setShopPhotoFiles} onUploadPhotos={uploadShopPhotos} onRemovePhoto={removeShopPhoto} onEditProduct={product=>setProductForm({...product})} onDeleteProduct={deleteProduct} busy={busy}/>}
    {checkout&&activeShop&&<CheckoutDialog shop={activeShop} cartItems={cartItems} cartTotal={cartTotal} error={error} busy={busy} onClose={()=>setCheckout(false)} onSubmit={placeOrder} onErrorClear={clearError}/>}
    {orderResult&&<OrderConfirmationDialog result={orderResult} onClose={()=>setOrderResult(null)}/>}
    {productForm&&<ProductFormDialog product={productForm} busy={busy} error={error} onClose={()=>setProductForm(null)} onSubmit={saveProduct} onErrorClear={clearError}/>}
    {productToDelete&&<ConfirmDialog title="Delete product?" message={`Remove ${productToDelete.name} from your catalog?`} confirmLabel="Delete" busy={busy} onConfirm={confirmDeleteProduct} onCancel={()=>setProductToDelete(null)}/>}
  </div>;
}
