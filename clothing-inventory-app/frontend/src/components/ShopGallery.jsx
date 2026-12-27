export default function ShopGallery({images,shopName}) {
  if(!images.length)return null;
  return <section className="shopGallery"><div className="shopGalleryHeading"><span className="eyebrow">INSIDE THE STORE</span><h2>Shop photos <small>{images.length}</small></h2></div><div className="shopGalleryGrid">{images.map((image,index)=><a className="shopGalleryPhoto" href={image} target="_blank" rel="noreferrer" key={image}><img src={image} alt={`${shopName} photo ${index+1}`} loading="lazy"/></a>)}</div></section>;
}
