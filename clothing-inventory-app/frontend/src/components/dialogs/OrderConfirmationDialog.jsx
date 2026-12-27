import {money} from '../../constants/marketplace';

export default function OrderConfirmationDialog({result,onClose}) {
  return <div className="dialogBackdrop" onMouseDown={event=>{if(event.target===event.currentTarget)onClose();}}><section className="successDialog" role="dialog" aria-modal="true"><div className="successMark">✓</div><span className="eyebrow">ORDER PLACED</span><h2>Thank you for shopping local.</h2><p>Your order number is <strong>{result.orderNumber}</strong>. The shop can now prepare it.</p><div className="checkoutTotal"><span>Order total</span><strong>{money(result.total)}</strong></div><p className="paymentNote">Pay at the shop or when your delivery arrives. Stock has been updated.</p><button className="buttonDark full" onClick={onClose}>Continue browsing</button></section></div>;
}
