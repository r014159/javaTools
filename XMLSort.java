import javax.xml.parsers.*;
import org.w3c.dom.*; 
import java.util.*; 
import java.util.regex.*;
import java.io.*;
import javax.xml.transform.dom.*;
import javax.xml.transform.*; 
import javax.xml.transform.dom.*; 
import javax.xml.transform.stream.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.* ; 

public class XMLSort{
	private Document d ; 
	static DocumentBuilder db; 
	static Document doc =null; 


	private static Lexx lexer ; 
	public static void runStatement( String cmd ) {
	
	}
	public static void setup(Path p){
		setup(p, null); 
	}
	public static void setup( Path p, Path out){

			try{
			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
	
			//dbf.setValidating(true);


			db =  dbf.newDocumentBuilder() ; 



			try( FileInputStream fis = new FileInputStream(p.toString())){

String xslt = """
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0"><xsl:output method="xml" omit-xml-declaration="yes"/><xsl:strip-space elements="*"/><xsl:template match="@*|node()"><xsl:copy><xsl:apply-templates select="@*|node()"/></xsl:copy></xsl:template></xsl:stylesheet>""";

				TransformerFactory tf = TransformerFactory.newInstance();

				Templates tmpl = tf.newTemplates( new StreamSource( new ByteArrayInputStream(xslt.getBytes(StandardCharsets.UTF_8)) ) ); 
				
				Transformer transformer = tmpl.newTransformer();
								
				DOMResult dr = new DOMResult();
				ByteArrayOutputStream baos = new ByteArrayOutputStream();  
				Result result = new StreamResult( baos);
				transformer.transform(new StreamSource(fis), result ) ; 
				//transformer.setOutputProperty(OutputKeys.INDENT, "no");
				

				doc = db.parse( new ByteArrayInputStream(baos.toString().getBytes(StandardCharsets.UTF_8)));
				//doc.normalizeDocument();
				//Visitor v = new XMLSort().new Command(  "sort by project > dependencies > dependency using innerText from gropupid").getViz(); 
				//v.visit(doc);	
				lexer=new Lexx(); 
				Lexx.Procedure sortProc1 = lexer.new Procedure(){
					public  void call( LinkedList<String> params ) {
						if( params.get(0).equalsIgnoreCase("sort") ) {

							LinkedList<Node> results = Utils.search( doc, params.get(2) ) ; 

							if( params.get(4).equalsIgnoreCase(":innertext") ){
								HashMap<Node, String> sortMapping = new HashMap<Node, String>(); 
								
								results.forEach( e -> {
									LinkedList<Node> r = Utils.search( e, params.get(6) ); 
									if( !r.isEmpty() ) {
										sortMapping.put( e , r.get(0).getTextContent()); 
		
									} 

								}); 


								Utils.sort( sortMapping ) ; 

							}
						}
					} 				
				};
				
				Lexx.Procedure sortProc2 = lexer.new Procedure(){
					public  void call( LinkedList<String> params ) {
						if( params.get(0).equalsIgnoreCase("sort") ) {
							LinkedList<Node> results = Utils.search( doc, params.get(2)+"/*" ) ; 
							if( params.get(4).equalsIgnoreCase(":childnodes") ){
								
								Utils.sort( results.get(0).getParentNode(), results ) ; 
							}
						}
					} 				
				}; 
				
				Lexx.Procedure sortProc3 = lexer.new Procedure(){
					public  void call( LinkedList<String> params ) {
						if( params.get(0).equalsIgnoreCase("sort") ) {
							LinkedList<Node> results = Utils.search( doc, params.get(2) +"/*") ; 
							if( params.get(4).equalsIgnoreCase(":childnodetext") ){
								Utils.sortByChildNodeText( results.get(0).getParentNode(), results ) ; 
							}
						}
					} 				
				}; 				

				Lexx.Procedure printProc = lexer.new Procedure(){
					public  void call( LinkedList<String> params ) {
						if( params.get(0).equalsIgnoreCase("print") ) {


							try{
								if( out != null ) {
									Utils.printDocument( doc, new FileOutputStream( out.toString() ) ) ; 
								}else{
									Utils.printDocument( doc, System.out ) ; 
								}
							}catch( Exception _  ) {
								System.out.println( "An error occured " ) ; 
							}

						}
					} 				
				};				
				lexer.addSub( sortProc1 ) ; 
				lexer.addSub( sortProc2 );
				lexer.addSub( sortProc3 );
				lexer.addSub( printProc ) ; 
				

				
				
			}catch( RuntimeException e ) {
				e.printStackTrace();
			}catch( Exception e ) {
				e.printStackTrace();
			}

		}catch( Exception e ) {
			e.printStackTrace();
		}	
	
	}
	public static void main(String[] args ) {


		
		if( args.length  == 0 ) {
			System.err.println( "Please specify the file name as a parameter " ) ; 
			return ;
		}
		if( args.length > 0 ) {
			// test for file exists 
			Path p = FileSystems.getDefault().getPath( args[0] ) ; 
			if( !Files.isReadable ( p  )  ) {
				System.out.println( "The file specified " + args[0] + " is not readable!" ) ;
				return ;  
			}
			if( Files.notExists ( p  )  ) {
				System.out.println( "The file specified " + args[0] + " does not exist!" ) ;
				return ;  
			}
			if( args.length > 1 ) {
				Path outputFile = FileSystems.getDefault().getPath( args[1] ) ; 
				setup(p, outputFile); 
			}else{
				setup(p); 
			}
			BufferedReader r = new BufferedReader( new InputStreamReader( System.in ) ) ; 
			String input = ""; 
			do{
				try{
					input = r.readLine(); 
					if( input.equalsIgnoreCase("help") ){
						System.out.println( "Supported commands are : " ); 
						System.out.println( """
						-print [prints the in memory XML file]
						-sort  [operates on the XML file in memory]
						-exit  [exists the prompt]
						sort by nodename > nodename > nodename using :innertext of nodename
						example for a pom file 
						sort by project > dependencies > dependency using :innertext of artifactid
						This will sort all the dependency nodes by the child element inner text of artfact id
						sort by project > properties using :childnodes 
						This will sort all the child nodes of properties using node name
						sort by project > modules using :childnodetext
						This will sort all the child nodes of module using their text
						"""); 
					}else if( !input.equalsIgnoreCase("exit")){
						lexer.parseLine(input); 
					}
				}catch( Exception e ) {
					e.printStackTrace(); 
				}
			}while( !input.equalsIgnoreCase("exit")) ; 

			
		}
		
		


	}



public interface Visitor{
	public void visit(Document d);
}
public class Utils {

	
	public static LinkedList<Node> search( Node n, String path ) {
		String[] searchParam = path.split("/"); 
		LinkedList<Node> acc = new LinkedList<Node>(); 
		Utils u = new XMLSort().new Utils(); 
		u.dfs( n, 0, searchParam, acc ) ; 
		
		
		return acc; 
	}
	public static void sort( HashMap<Node, String> items) {
		HashMap<Node, SortedSet<Node>> parentList = new HashMap<Node, SortedSet<Node>>(); 
		
		items.forEach( ( k, v ) -> {
			
			if( parentList.get( k.getParentNode() )!=null  ){
				//add 
				Node tempParent = k.getParentNode(); 
				Node p = tempParent.removeChild(k);
				parentList.get(tempParent).add( p ) ; 
			}else{
				SortedSet<Node> container = new TreeSet<Node>( (a, b) -> {
					return items.get( a).compareTo(items.get(b) );
				} ); 
				parentList.put( k.getParentNode(),  container ) ; 
				Node p = k.getParentNode().removeChild(k);
				container.add( p ) ; 
			}
			

		});
		
		parentList.forEach( ( k, v ) -> {
			for( Node p : v ) {
				k.appendChild(p); 
			}
		});
	}
	public static void sort( Node parent, List<Node> children ) {
		SortedSet<Node> items = new TreeSet<Node>( ( a, b) -> {
			return a.getNodeName().compareTo(b.getNodeName());
		});
		children.forEach( a ->{ 
			Node x = parent.removeChild(a);
			items.add(x);
		}); 
		items.forEach( c -> {
			parent.appendChild(c);
		});
		
	}
	public static void sortByChildNodeText( Node parent, List<Node> children ) {
		SortedSet<Node> items = new TreeSet<Node>( ( a, b) -> {
			return a.getTextContent().compareTo(b.getTextContent());
		});
		children.forEach( a ->{ 
			Node x = parent.removeChild(a);
			items.add(x);
		}); 
		items.forEach( c -> {
			parent.appendChild(c);
		});
		
	}	
	private void dfs( Node n, int level, String[] search, LinkedList<Node> accumulator ) {
		if( n == null ) 
			return ;


		
		if( n.getFirstChild() == null || n.getFirstChild().getNodeType() == Node.TEXT_NODE ) 
			return ; 
			
		for( int i = 0 ;i < n.getChildNodes().getLength() ; i++ ) {
			if( n.getChildNodes().item(i).getNodeName().equalsIgnoreCase(search[level])) {
				if( level == search.length -1 ) {
					accumulator.add( n.getChildNodes().item(i) ) ; 

				}else{
					dfs ( n.getChildNodes().item(i), level+1, search, accumulator ) ; 
				}
			}else if( search[level].equalsIgnoreCase("*") ) {
				//match any *

				accumulator.add(   n.getChildNodes().item(i)  ); 

			}
		}

	}
	
	public static void printDocument(Document doc, OutputStream out) throws IOException, TransformerException {
	    TransformerFactory tf = TransformerFactory.newInstance();
	    Transformer transformer = tf.newTransformer();
	    transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
	    transformer.setOutputProperty(OutputKeys.METHOD, "xml");
	    transformer.setOutputProperty(OutputKeys.INDENT, "yes");
	    transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
	    transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

	    transformer.transform(new DOMSource(doc), 
		 new StreamResult(new OutputStreamWriter(out, "UTF-8")));
	}
	
}


}
