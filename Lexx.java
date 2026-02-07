import java.util.*;
public class Lexx{

	public String failString =""; 
	public boolean isSuccessfull=false; 
	List<Token> syntaxTree = new ArrayList<Token>(); 
	List<Procedure> subs = new ArrayList<Procedure>(); 
	public Lexx(){
		syntaxTree.add( new Token( "print", Token.type.KEYWORD ) ); 
		
		//add binary operator
		//syntaxTree.add( new Token( ">" , Token.type.BINARY_PATH_OPERATOR)); 
		
		// add sort critieria by inner text
		Token sortToken = new Token( "sort", Token.type.KEYWORD); 
		Token byToken 	= new Token( "by", Token.type.KEYWORD); 
		Token strToken 	= new Token( "", Token.type.STRING);
		Token usingToken= new Token( "using" , Token.type.KEYWORD ); 
		Token iTextToken= new Token( ":innertext", Token.type.KEYWORD); 
		Token nodeToken = new Token( ":childnodes", Token.type.KEYWORD);
		Token childnodetext = new Token( ":childnodetext", Token.type.KEYWORD);
		Token ofToken	= new Token(  "of", Token.type.KEYWORD ); 

		Token endStrToken = new Token( "", Token.type.STRING ) ; 
		
		sortToken.childTokens.add(byToken); 
		byToken.childTokens.add(strToken); 
		strToken.childTokens.add(usingToken); 
		strToken.childTokens.add(nodeToken); 
		usingToken.childTokens.add( iTextToken); 
		usingToken.childTokens.add(nodeToken); 
		usingToken.childTokens.add(childnodetext);
		iTextToken.childTokens.add( ofToken); 
		//nodeToken.childTokens.add( strToken ) ; 
		ofToken.childTokens.add( endStrToken); 
		
		syntaxTree.add( sortToken ) ; 
		
		
		
	}
	
	
	public void addSub( Procedure proc) {
		subs.add( proc ); 
	}
	public void notifySubs( LinkedList<String> p ) {
		subs.forEach( e -> {
			e.call( p ) ; 
		} );
	}

	void  validateSyntax(LinkedList<String> params, LinkedList<String> line, int idx, List<Token> t){

		if( t.isEmpty() ){
			if( idx > params.size() ){
				throw new RuntimeException( "No more syntax expected");  
			}	
			isSuccessfull = true; 
			return ; 
		}


		for( Token tk : t ) {
			if( tk.tokenType == Token.type.KEYWORD  ){

				try{
					if( tk.value.equalsIgnoreCase(line.get(idx)) ){
						params.add( tk.value ) ; 
						validateSyntax( params, line, idx+1, tk.getChildTokens() ); 
					}else{
						failString = "expected keyword  failed to exist {"+ tk.value+"}";
					}
				}catch( Exception e ) {
					e.printStackTrace(); 
					failString = "expected keyword  failed to exist {"+ tk.value+"}";

				}
			} 
			try{
				if( tk.tokenType == Token.type.STRING  ) {
					// in theory here you could look for String operators 
					params.add( line.get( idx )  ) ; 
					validateSyntax( params, line, idx+1, tk.getChildTokens() ) ;  
				}
			}catch( Exception e ) {
				failString = "Expected value failed please revisit" ; 
			}
		}	
	
	}

	public void parseLine(String line ) {
		String tokens[] = line.trim().split(" "); 

		LinkedList<String> ll = new LinkedList<String>(); 
		for( int i = 0 ; i < tokens.length; i++ ) {
			if( tokens[i].length() > 0 ){
				ll.add(tokens[i]);
			}
		}
		LinkedList<String> params = new LinkedList<String>(); 
		
		
		//operator pass
		if( !ll.isEmpty()){
			InlineStackOpProcessor isop = this.new InlineStackOpProcessor(">", ll ); 
			isop.process(); 
		}
		
		// keyword pass
		if( !ll.isEmpty()){

			for( Token root : syntaxTree ) {

				if( ll.get(0).equalsIgnoreCase( root.value) ) {

					params.add( root.value ) ; 
					validateSyntax( params, ll, 1, root.getChildTokens() ) ; 
				}
			}
		}


		if( !isSuccessfull ) 
			throw new RuntimeException( failString ) ; 
		//call stuff
		notifySubs(params ) ; 


	}

	public static void main ( String args[] ) {
		String line = " sort by project > dependencies > dependency using :innertext of artifactid"; 
		
		Lexx lexer=new Lexx(); 
		Procedure p = lexer.new Procedure(){

			public  void call( LinkedList<String> params ) {
				if( params.get(0).equalsIgnoreCase("sort") ) {

					if( params.get(4).equalsIgnoreCase(":innertext") ){
						System.out.println( "using "+ params.get(4) ) ;
						System.out.println( "key " + params.get(6) ) ;  
					}
				}
			} 
			
		}; 
		lexer.addSub( p  ) ; 
		lexer.parseLine( line );
		
	}
	
	
	public class Token{
		public String value ; 
		public enum type{
			KEYWORD,
			BINARY_PATH_OPERATOR,
			STRING;
		}
		public type tokenType ; 
		public LinkedList<Token> childTokens = new LinkedList<Token>(); 
		public Token( String value, type t) {
			this.value = value; 
			tokenType = t; 		
		}
		
		public String toString(){
			return value; 
		}
		public static String binaryPathOp(String left, String right ){
			return new String( left + "/"+ right ); 
		}
		public LinkedList<Token> getChildTokens(){
			return childTokens ; 
		}
	}
	
	public  class Procedure{

		public  void call( LinkedList<String> params ) {

		} 
	}
	public class InlineStackOpProcessor{
		String operator = null; 
		LinkedList<String> line =null; 

		private int lastWorkingIndex = -1 ; 
		public InlineStackOpProcessor( String op, LinkedList<String> v ) {
			operator = op; 
			line = v; 
		}
		public void process ( ) {

			int cur = 0 ; 
			do{
				if( line.size() > cur+2 ) {
					if( line.get(cur+1).equalsIgnoreCase(operator)  && !line.get(cur+2).equalsIgnoreCase(operator) ) {
						line.set( cur, line.get(cur) + "/"+ line.get(cur+2) ) ; 
						line.remove( cur+2); 
						line.remove( cur+1); 
						
					}else{
						cur++; 
					}
				
				}else{
					break; 
				}

			}while( !line.isEmpty() ); 

		}
	}

}
