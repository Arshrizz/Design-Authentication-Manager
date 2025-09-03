import java.util.HashMap;
import java.util.Map;

class TokenNode 
{
  String tokenId;
  int expiryTime;
  TokenNode prev;
  TokenNode next;

  public TokenNode(String tokenId, int expiryTime) 
  {
    this.tokenId = tokenId;
    this.expiryTime = expiryTime;
  }
}

class AuthenticationManager 
{
  private int timeToLive;
  private Map<String, TokenNode> tokenMap;
  private TokenNode head;
  private TokenNode tail;

  public AuthenticationManager(int tol) 
  {
    timeToLive = tol;
    tokenMap = new HashMap<>();
    head = new TokenNode(null, 0);
    tail = new TokenNode(null, 0);
    head.next = tail;
    tail.prev = head;
  }

  public void generate(String tokenId, int currentTime) 
  {
    purgeExpiredTokens(currentTime);
    int expiry = currentTime + timeToLive;
    TokenNode newNode = new TokenNode(tokenId, expiry);
    addNodeToTail(newNode);
    tokenMap.put(tokenId, newNode);
  }

  public void renew(String tokenId, int currentTime) 
  {
    purgeExpiredTokens(currentTime);
    if (tokenMap.containsKey(tokenId)) 
    {
      TokenNode tokenNode = tokenMap.get(tokenId);
      if (tokenNode.expiryTime > currentTime) 
      {
        removeNode(tokenNode);
        tokenNode.expiryTime = currentTime + timeToLive;
        addNodeToTail(tokenNode);
      }
    }
  }

  public int countUnexpiredTokens(int currentTime) 
  {
    purgeExpiredTokens(currentTime);
    return tokenMap.size();
  }

  private void purgeExpiredTokens(int currentTime) {
    while (head.next != tail && head.next.expiryTime <= currentTime) 
    {
      tokenMap.remove(head.next.tokenId);
      removeNode(head.next);
    }
  }

  private void addNodeToTail(TokenNode node) 
  {
    TokenNode lastNode = tail.prev;
    lastNode.next = node;
    node.prev = lastNode;
    node.next = tail;
    tail.prev = node;
  }

  private void removeNode(TokenNode node) 
  {
    node.prev.next = node.next;
    node.next.prev = node.prev;
  }
}

