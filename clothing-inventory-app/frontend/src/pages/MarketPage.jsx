import {categories,categoryLabel} from '../constants/marketplace';
import Topbar from '../components/Topbar';
import ShopImage from '../components/ShopImage';
import Alert from '../components/Alert';
import Footer from '../components/Footer';

export default function MarketPage({shops,search,setSearch,category,setCategory,loadShops,onOpenShop,onRegister,onHome,onOwner,owner,error,onErrorClear}) {
  function toggleCategory(value) {
    setCategory(current=>current.includes(value)?current.filter(item=>item!==value):[...current,value]);
  }
  const selectedLabels=category.map(categoryLabel);
  const heading=selectedLabels.length===0?'Local shops':selectedLabels.length===1?selectedLabels[0]:`${selectedLabels.length} selected categories`;

  return <><Topbar onHome={onHome} onOwner={onOwner} owner={owner}/><main className="marketMain">
    <section className="marketHero"><div><span className="eyebrow">YOUR NEIGHBOURHOOD, IN ONE PLACE</span><h1>Find the right shop<br/><em>around Daltonganj.</em></h1><p>Explore local stores, compare products and prices, and order directly from the shop.</p></div><div className="heroStamp"><span>LOCAL</span><strong>Medininagar</strong><small>Jharkhand · India</small></div></section>
    <div className="searchBar"><span>⌕</span><input value={search} onChange={event=>setSearch(event.target.value)} onKeyDown={event=>{if(event.key==='Enter')loadShops(search,category);}} placeholder="Search shops, products or categories" aria-label="Search shops"/><button onClick={()=>loadShops(search,category)}>Search</button></div>
    <section className="categoryPicker" aria-label="Filter shops by category"><div className="categoryPickerHeader"><div><span className="eyebrow">FILTER THE DIRECTORY</span><h2>Browse categories</h2></div>{category.length>0&&<button className="clearCategoryButton" onClick={()=>setCategory([])}>Clear selection</button>}</div><div className="categoryChips">{categories.map(item=>{const selected=category.includes(item.value);return <button key={item.value} type="button" aria-pressed={selected} className={`categoryChip ${selected?'selected':''}`} onClick={()=>toggleCategory(item.value)}><img src={item.image} alt=""/><span>{item.label}</span><span className="categoryChipCheck" aria-hidden="true">{selected?'✓':'+'}</span></button>;})}</div>{category.length>0&&<p className="selectedCategories"><span className="selectedCategoriesCheck">✓</span><span>Showing shops in <strong>{selectedLabels.join(' + ')}</strong></span><span className="selectedCount">{category.length} selected</span></p>}</section>
    <section className="sectionBlock shopSection"><div className="sectionHeading"><div><span className="eyebrow">NEAR YOU</span><h2>{heading}</h2>{category.length>0&&<p className="categoryResultsHint">Shops matching any selected category</p>}</div><span className="resultCount">{shops.length} {shops.length===1?'shop':'shops'}</span></div>{error&&<Alert message={error} onDismiss={onErrorClear}/>}<div className="shopGrid">{shops.map(shop=><button key={shop.id} className="shopCard" onClick={()=>onOpenShop(shop)}><ShopImage shop={shop}/><div className="shopCardBody"><div className="shopCardMeta"><span className="typeTag">{categoryLabel(shop.category)}</span><span className="arrowCircle">↗</span></div><h3>{shop.name}</h3><p className="shopAddress">{shop.address}, {shop.town}</p><div className="shopHours"><span>◷</span>{shop.openingTime&&shop.closingTime?`${shop.openingTime} – ${shop.closingTime}`:'Hours listed by shop'}</div></div></button>)}</div>{!shops.length&&!error&&<div className="emptyStores"><span className="emptyIcon">⌂</span><h3>No shops found for these filters</h3><p>Try another category, clear your selection, or browse all local shops.</p><button className="buttonLight" onClick={()=>{setCategory([]);setSearch('');}}>Clear filters</button>{onRegister&&<button className="buttonDark" onClick={onRegister}>List your shop</button>}</div>}</section>
  </main><Footer/></>;
}
