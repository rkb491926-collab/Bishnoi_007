switch (status) {
    case "OK":
    case "SUCCESS":
        // Key verified -> open loader
        break;
    case "EXPIRED":
        // Show key expired message
        break;
    default:
        // Show invalid key message
        break;
}
