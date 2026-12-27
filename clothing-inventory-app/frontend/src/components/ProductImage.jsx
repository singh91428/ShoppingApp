export default function ProductImage({product}) {
  return product.imageUrl?<img className="productImage" src={product.imageUrl} alt={product.name}/>:<div className="productImage productPlaceholder"><span>✳</span><small>{product.category||'LOCAL PRODUCT'}</small></div>;
}
