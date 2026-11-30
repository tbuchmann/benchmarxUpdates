/**
 */
package Java;

import org.eclipse.emf.common.util.EList;

import org.eclipse.emf.ecore.EObject;

/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>Compilation Unit</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Java.CompilationUnit#getPackageDecl <em>Package Decl</em>}</li>
 *   <li>{@link Java.CompilationUnit#getImports <em>Imports</em>}</li>
 *   <li>{@link Java.CompilationUnit#getTypeDeclarations <em>Type Declarations</em>}</li>
 * </ul>
 *
 * @see Java.JavaPackage#getCompilationUnit()
 * @model
 * @generated
 */
public interface CompilationUnit extends EObject {
	/**
	 * Returns the value of the '<em><b>Package Decl</b></em>' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Package Decl</em>' containment reference.
	 * @see #setPackageDecl(PackageDeclaration)
	 * @see Java.JavaPackage#getCompilationUnit_PackageDecl()
	 * @model containment="true"
	 * @generated
	 */
	PackageDeclaration getPackageDecl();

	/**
	 * Sets the value of the '{@link Java.CompilationUnit#getPackageDecl <em>Package Decl</em>}' containment reference.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Package Decl</em>' containment reference.
	 * @see #getPackageDecl()
	 * @generated
	 */
	void setPackageDecl(PackageDeclaration value);

	/**
	 * Returns the value of the '<em><b>Imports</b></em>' containment reference list.
	 * The list contents are of type {@link Java.ImportDeclaration}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Imports</em>' containment reference list.
	 * @see Java.JavaPackage#getCompilationUnit_Imports()
	 * @model containment="true"
	 * @generated
	 */
	EList<ImportDeclaration> getImports();

	/**
	 * Returns the value of the '<em><b>Type Declarations</b></em>' containment reference list.
	 * The list contents are of type {@link Java.TypeDeclaration}.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Type Declarations</em>' containment reference list.
	 * @see Java.JavaPackage#getCompilationUnit_TypeDeclarations()
	 * @model containment="true"
	 * @generated
	 */
	EList<TypeDeclaration> getTypeDeclarations();

} // CompilationUnit
