export default function Alert({message,onDismiss}) {
  return <div role="alert" className="alertBox">{message}<button onClick={onDismiss} aria-label="Dismiss">×</button></div>;
}
